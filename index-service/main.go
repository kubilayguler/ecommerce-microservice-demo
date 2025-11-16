package main

import (
	"aggregator-service/routes"
	"fmt"
	"log"
	"os"
)

func main() {
	port := os.Getenv("PORT")
	if port == "" {
		port = "8090"
	}
	if os.Getenv("GIN_MODE") == "" {
		_ = os.Setenv("GIN_MODE", "release")
	}
	r := routes.SetupRouter()
	addr := fmt.Sprintf(":%s", port)
	log.Printf("index-service listening on %s", addr)
	if err := r.Run(addr); err != nil {
		log.Fatalf("failed to start gin server: %v", err)
	}
}
