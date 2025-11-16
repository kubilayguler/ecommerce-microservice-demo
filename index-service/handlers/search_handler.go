package handlers

import (
	"bytes"
	"encoding/json"
	"io"
	"log"
	"net/http"

	"github.com/gin-gonic/gin"
)

func SearchProducts(c *gin.Context) {
	query := c.DefaultQuery("q", "") // ?q=usb gibi

	// Elasticsearch query body
	searchBody := map[string]interface{}{
		"size": 20,

		"query": map[string]interface{}{
			"match": map[string]interface{}{
				"name": query,
			},
		},
	}

	bodyBytes, _ := json.Marshal(searchBody)
	res, err := http.Post("http://127.0.0.1:9200/products/_search",
		"application/json",
		bytes.NewBuffer(bodyBytes))

	if err != nil {
		log.Println("Elasticsearch bağlantı hatası:", err)
		c.JSON(http.StatusInternalServerError, gin.H{"error": "ES bağlantı hatası"})
		return
	}
	defer res.Body.Close()

	responseData, _ := io.ReadAll(res.Body)

	var esResponse map[string]interface{}
	_ = json.Unmarshal(responseData, &esResponse)

	c.JSON(http.StatusOK, esResponse)
}
