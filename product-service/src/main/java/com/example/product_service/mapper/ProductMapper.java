package com.example.product_service.mapper;

import com.example.product_service.model.dto.ProductDto;
import com.example.product_service.model.jpa.ProductEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    // Spring'in yapılandırdığı ObjectMapper'ı inject et
    private final ObjectMapper objectMapper;

    public ProductEntity toEntity(ProductDto dto) {
        ProductEntity entity = new ProductEntity();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setCategory(dto.getCategory());
        entity.setIndexStatus(dto.getIndexStatus());

        // Timestamps
        LocalDateTime now = LocalDateTime.now();
        if (dto.getCreatedAt() != null) {
            entity.setCreatedAt(dto.getCreatedAt());
        } else {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);

        return entity;
    }

    public ProductDto toDto(ProductEntity entity) {
        ProductDto dto = new ProductDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setCategory(entity.getCategory());
        dto.setIndexStatus(entity.getIndexStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setDeletedAt(entity.getDeletedAt());
        return dto;
    }

    public void updateEntityFromDto(ProductDto dto, ProductEntity entity) {
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getCategory() != null) {
            entity.setCategory(dto.getCategory());
        }
        if (dto.getIndexStatus() != null) {
            entity.setIndexStatus(dto.getIndexStatus());
        }
        entity.setUpdatedAt(LocalDateTime.now());
    }

    public String toJson(ProductEntity entity) {
        try {
            // Spring'in yapılandırdığı ObjectMapper kullan (JSR310 modülü ile)
            return objectMapper.writeValueAsString(entity);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }
}