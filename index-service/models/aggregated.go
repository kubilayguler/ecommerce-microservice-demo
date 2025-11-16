package models

type Product struct {
	ID   uint   `json:"id"`
	Name string `json:"name"`
}

type Price struct {
	ID        uint `json:"ID"`
	ProductID uint `json:"product_id"`
	Price     uint `json:"price"`
}

type AggregatedProduct struct {
	ProductID   uint   `json:"product_id"`
	ProductName string `json:"product"`
	Price       uint   `json:"price"`
}
