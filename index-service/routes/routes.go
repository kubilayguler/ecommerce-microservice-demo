package routes

import (
	"aggregator-service/controllers"

	"github.com/gin-gonic/gin"
)

func SetupRouter() *gin.Engine {
	r := gin.Default()

	r.GET("/aggregated", controllers.GetAggregatedProductsPaginated())
	r.GET("/aggregated/cheapest", controllers.GetCheapestProducts())
	r.GET("/aggregated/:id", controllers.GetAggregatedProduct())

	return r
}
