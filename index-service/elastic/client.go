package elastic

import (
	"log"
	"os"
	"strings"
	"sync"

	"github.com/elastic/go-elasticsearch/v8"
)

var (
	client *elasticsearch.Client
	once   sync.Once
)

func GetClient() *elasticsearch.Client {
	once.Do(func() {
		addresses := parseAddresses(getEnv("ELASTICSEARCH_URLS", getEnv("ELASTICSEARCH_URL", "http://localhost:9200")))
		cfg := elasticsearch.Config{
			Addresses: addresses,
		}
		if user := os.Getenv("ELASTICSEARCH_USERNAME"); user != "" {
			cfg.Username = user
			cfg.Password = os.Getenv("ELASTICSEARCH_PASSWORD")
		}
		es, err := elasticsearch.NewClient(cfg)
		if err != nil {
			log.Fatalf("Elasticsearch bağlantı hatası: %s", err)
		}
		client = es
	})
	return client
}

func parseAddresses(raw string) []string {
	parts := strings.Split(raw, ",")
	result := make([]string, 0, len(parts))
	for _, part := range parts {
		trimmed := strings.TrimSpace(part)
		if trimmed != "" {
			result = append(result, trimmed)
		}
	}
	if len(result) == 0 {
		return []string{"http://localhost:9200"}
	}
	return result
}

func getEnv(key, fallback string) string {
	if val := os.Getenv(key); val != "" {
		return val
	}
	return fallback
}
