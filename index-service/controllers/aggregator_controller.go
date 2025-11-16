package controllers

import (
	"aggregator-service/elastic"
	"aggregator-service/models"
	"bytes"
	"context"
	"encoding/json"
	"log"
	"net/http"
	"strconv"

	"github.com/gin-gonic/gin"
)

func GetAggregatedProduct() gin.HandlerFunc {
	return func(c *gin.Context) {
		id := c.Param("id")
		es := elastic.GetClient()

		// --- PRODUCT
		resProd, err := es.Get("products", id)
		if err != nil || resProd.IsError() {
			c.JSON(http.StatusNotFound, gin.H{"error": "Product not found"})
			return
		}
		defer resProd.Body.Close()

		var prodHit struct {
			Source models.Product `json:"_source"`
		}
		if err := json.NewDecoder(resProd.Body).Decode(&prodHit); err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Product decode error"})
			return
		}

		// --- PRICE
		query := map[string]interface{}{
			"query": map[string]interface{}{
				"term": map[string]interface{}{
					"product_id": id,
				},
			},
		}
		var buf bytes.Buffer
		json.NewEncoder(&buf).Encode(query)

		resPrice, err := es.Search(
			es.Search.WithContext(context.Background()),
			es.Search.WithIndex("prices"),
			es.Search.WithBody(&buf),
			es.Search.WithTrackTotalHits(true),
		)
		if err != nil || resPrice.IsError() {
			c.JSON(http.StatusNotFound, gin.H{"error": "Price not found"})
			return
		}
		defer resPrice.Body.Close()

		var priceResp struct {
			Hits struct {
				Hits []struct {
					Source models.Price `json:"_source"`
				} `json:"hits"`
			} `json:"hits"`
		}
		if err := json.NewDecoder(resPrice.Body).Decode(&priceResp); err != nil || len(priceResp.Hits.Hits) == 0 {
			c.JSON(http.StatusNotFound, gin.H{"error": "Price not found"})
			return
		}

		// --- Combine
		aggregated := models.AggregatedProduct{
			ProductID:   prodHit.Source.ID,
			ProductName: prodHit.Source.Name,
			Price:       priceResp.Hits.Hits[0].Source.Price,
		}
		c.JSON(http.StatusOK, aggregated)
	}
}

func GetAggregatedProductsPaginated() gin.HandlerFunc {
	return func(c *gin.Context) {
		es := elastic.GetClient()

		pageStr := c.DefaultQuery("page", "1")
		limitStr := c.DefaultQuery("limit", "50")

		page, _ := strconv.Atoi(pageStr)
		limit, _ := strconv.Atoi(limitStr)

		if limit < 1 || limit > 10000 {
			c.JSON(http.StatusBadRequest, gin.H{
				"error": "Limit geçersiz. 1 ile 10000 arasında olmalı.",
			})
			return
		}
		offset := (page - 1) * limit

		// 1. Products'ı tek sorguda al
		query := map[string]interface{}{
			"from": offset,
			"size": limit,
			"query": map[string]interface{}{
				"match_all": map[string]interface{}{},
			},
		}
		var buf bytes.Buffer
		json.NewEncoder(&buf).Encode(query)

		resProd, err := es.Search(
			es.Search.WithIndex("products"),
			es.Search.WithBody(&buf),
		)
		if err != nil || resProd.IsError() {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Product index error"})
			return
		}
		defer resProd.Body.Close()

		var prodResp struct {
			Hits struct {
				Hits []struct {
					ID     string         `json:"_id"`
					Source models.Product `json:"_source"`
				} `json:"hits"`
			} `json:"hits"`
		}
		if err := json.NewDecoder(resProd.Body).Decode(&prodResp); err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Product decode error"})
			return
		}

		// 2. Tüm product_id'leri topla
		productIDs := make([]interface{}, 0)
		idToName := make(map[uint]string)

		for _, hit := range prodResp.Hits.Hits {
			product := hit.Source
			productIDs = append(productIDs, product.ID)
			idToName[product.ID] = product.Name
		}

		// 3. Price'ları tek sorguda al (terms query)
		priceQuery := map[string]interface{}{
			"size": len(productIDs),
			"query": map[string]interface{}{
				"terms": map[string]interface{}{
					"product_id": productIDs,
				},
			},
		}
		var priceBuf bytes.Buffer
		json.NewEncoder(&priceBuf).Encode(priceQuery)

		resPrice, err := es.Search(
			es.Search.WithIndex("prices"),
			es.Search.WithBody(&priceBuf),
		)
		if err != nil || resPrice.IsError() {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Price index error"})
			return
		}
		defer resPrice.Body.Close()

		var priceResp struct {
			Hits struct {
				Hits []struct {
					Source models.Price `json:"_source"`
				} `json:"hits"`
			} `json:"hits"`
		}
		if err := json.NewDecoder(resPrice.Body).Decode(&priceResp); err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Price decode error"})
			return
		}

		// 4. product_id → price map
		priceMap := make(map[uint]uint)
		for _, hit := range priceResp.Hits.Hits {
			priceMap[hit.Source.ProductID] = hit.Source.Price
		}

		// 5. Combine
		var aggregatedList []models.AggregatedProduct
		for id, name := range idToName {
			price, ok := priceMap[id]
			if !ok {
				continue // price yoksa atla
			}
			aggregatedList = append(aggregatedList, models.AggregatedProduct{
				ProductID:   id,
				ProductName: name,
				Price:       price,
			})
		}

		c.JSON(http.StatusOK, gin.H{
			"page":     page,
			"limit":    limit,
			"products": aggregatedList,
		})
	}
}

func GetCheapestProducts() gin.HandlerFunc {
	return func(c *gin.Context) {
		log.Printf("GetCheapestProducts called")
		es := elastic.GetClient()

		// --- Limit parametresi
		limitStr := c.DefaultQuery("limit", "10")
		limit, err := strconv.Atoi(limitStr)
		if err != nil || limit < 1 || limit > 1000 {
			c.JSON(http.StatusBadRequest, gin.H{"error": "Limit geçersiz. 1-1000 arası olmalı"})
			return
		}

		// --- search_after parametresi (pagination için)
		searchAfterPrice := c.Query("search_after_price")
		searchAfterID := c.Query("search_after_id")

		log.Printf("Search after params - price: '%s', id: '%s'", searchAfterPrice, searchAfterID)

		// --- 1. Price index: En ucuzları sırala (search_after ile pagination)
		priceQuery := map[string]interface{}{
			"size": limit,
			"sort": []map[string]interface{}{
				{"price": map[string]interface{}{"order": "asc"}},
				{"ID": map[string]interface{}{"order": "asc"}}, // _id yerine ID field kullan
			},
			"query": map[string]interface{}{
				"match_all": map[string]interface{}{},
			},
		}

		// search_after parametreleri varsa ekle - HER İKİSİ DE GEREKLİ
		if searchAfterPrice != "" && searchAfterID != "" {
			priceVal, err := strconv.ParseUint(searchAfterPrice, 10, 32)
			if err != nil {
				log.Printf("Price parse error: %v", err)
				c.JSON(http.StatusBadRequest, gin.H{"error": "search_after_price geçersiz: " + err.Error()})
				return
			}

			idVal, err := strconv.ParseUint(searchAfterID, 10, 32)
			if err != nil {
				log.Printf("ID parse error: %v", err)
				c.JSON(http.StatusBadRequest, gin.H{"error": "search_after_id geçersiz: " + err.Error()})
				return
			}
			priceQuery["search_after"] = []interface{}{uint(priceVal), uint(idVal)}
			log.Printf("Added search_after: [%d, %d]", uint(priceVal), uint(idVal))
		} else if searchAfterPrice != "" || searchAfterID != "" {
			// Sadece birisi varsa hata ver
			c.JSON(http.StatusBadRequest, gin.H{"error": "search_after için hem price hem de id gerekli"})
			return
		}

		var priceBuf bytes.Buffer
		json.NewEncoder(&priceBuf).Encode(priceQuery)

		log.Printf("Elasticsearch query: %s", priceBuf.String())

		resPrice, err := es.Search(
			es.Search.WithIndex("prices"),
			es.Search.WithBody(&priceBuf),
		)
		if err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Elasticsearch connection error: " + err.Error()})
			return
		}
		if resPrice.IsError() {
			// Elasticsearch hata detaylarını al
			var errorResp map[string]interface{}
			json.NewDecoder(resPrice.Body).Decode(&errorResp)
			c.JSON(http.StatusInternalServerError, gin.H{
				"error":   "Price index error",
				"details": errorResp,
			})
			return
		}
		defer resPrice.Body.Close()

		var priceResp struct {
			Hits struct {
				Hits []struct {
					ID     string        `json:"_id"`
					Sort   []interface{} `json:"sort"`
					Source models.Price  `json:"_source"`
				} `json:"hits"`
			} `json:"hits"`
		}
		if err := json.NewDecoder(resPrice.Body).Decode(&priceResp); err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Price decode error"})
			return
		}

		// --- 2. product_id'leri topla
		productIDs := make([]interface{}, 0)
		for _, hit := range priceResp.Hits.Hits {
			productIDs = append(productIDs, hit.Source.ProductID)
		}

		// --- 3. product'ları terms ile getir
		productQuery := map[string]interface{}{
			"size": len(productIDs),
			"query": map[string]interface{}{
				"terms": map[string]interface{}{
					"ID": productIDs,
				},
			},
		}
		var productBuf bytes.Buffer
		json.NewEncoder(&productBuf).Encode(productQuery)

		resProd, err := es.Search(
			es.Search.WithIndex("products"),
			es.Search.WithBody(&productBuf),
		)
		if err != nil || resProd.IsError() {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Product index error"})
			return
		}
		defer resProd.Body.Close()

		var prodResp struct {
			Hits struct {
				Hits []struct {
					Source models.Product `json:"_source"`
				} `json:"hits"`
			} `json:"hits"`
		}
		if err := json.NewDecoder(resProd.Body).Decode(&prodResp); err != nil {
			c.JSON(http.StatusInternalServerError, gin.H{"error": "Product decode error"})
			return
		}

		// --- 4. ID -> ProductName map
		idToName := make(map[uint]string)
		for _, hit := range prodResp.Hits.Hits {
			idToName[hit.Source.ID] = hit.Source.Name
		}

		// --- 5. SIRALI sonuç: price listesi üzerinden dön
		var result []models.AggregatedProduct
		var lastPrice uint
		var lastID uint

		for i, priceHit := range priceResp.Hits.Hits {
			pid := priceHit.Source.ProductID
			price := priceHit.Source.Price

			if name, ok := idToName[pid]; ok {
				result = append(result, models.AggregatedProduct{
					ProductID:   pid,
					ProductName: name,
					Price:       price,
				})

				// Son elemanda pagination için sort değerlerini sakla
				if i == len(priceResp.Hits.Hits)-1 { // Son eleman
					// Sort değerlerini direkt kullan (bunlar Elasticsearch'ten gelen sıralama değerleri)
					if len(priceHit.Sort) >= 2 {
						if sortPrice, ok := priceHit.Sort[0].(float64); ok {
							lastPrice = uint(sortPrice)
						}
						if sortID, ok := priceHit.Sort[1].(float64); ok {
							lastID = uint(sortID)
						}
					} else {
						// Sort değerleri yoksa source'dan al
						lastPrice = price
						lastID = priceHit.Source.ID
					}

					log.Printf("Last element - price: %d, id: %d, sort: %v", lastPrice, lastID, priceHit.Sort)
				}
			}
		}

		// --- 6. JSON Response with pagination info
		response := gin.H{
			"count":   len(result),
			"results": result,
		}

		// Sonraki sayfa için search_after parametreleri (eğer sonuç limit kadar ise)
		if len(result) == limit {
			response["next_page"] = gin.H{
				"search_after_price": lastPrice,
				"search_after_id":    lastID,
			}
		}

		c.JSON(http.StatusOK, response)
	}
}
