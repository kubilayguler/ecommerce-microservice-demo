// CreateProductRequest.java
package com.example.product_service.model.dto;

import lombok.Data;

@Data
public class CreateProductRequest {
    private String name;
    private String description;
    private String category;
}