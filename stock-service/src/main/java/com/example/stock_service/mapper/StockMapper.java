package com.example.stock_service.mapper;

import com.example.stock_service.model.dto.StockDto;
import com.example.stock_service.model.jpa.StockEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class StockMapper {
    public StockEntity toEntity(StockDto dto) {
        StockEntity entity = new StockEntity();

        entity.setProductId(dto.getProductId());
        entity.setQuantity(dto.getQuantity());

        return entity;
    }

    public StockDto toDto(StockEntity entity) {
        StockDto dto = new StockDto();

        dto.setProductId(entity.getProductId());
        dto.setQuantity(entity.getQuantity());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setDeletedAt(entity.getDeletedAt());

        return dto;
    }

    public void updateEntityFromDto(StockDto dto, StockEntity entity) {
        if (dto == null || entity == null) return;

        entity.setQuantity(dto.getQuantity());
        entity.setUpdatedAt(LocalDateTime.now());

    }


//        private ProductDocument toDocument(StockDto dto) {
//        ProductDocument doc = new ProductDocument();
//        doc.setId(dto.getId());
//        doc.setName(dto.getName());
//        doc.setDescription(dto.getDescription());
//        doc.setCategory(dto.getCategory());
//        doc.setCreatedAt(dto.getCreatedAt());
//        doc.setUpdatedAt(dto.getUpdatedAt());
//        doc.setDeletedAt(dto.getDeletedAt());
//        return doc;
//    }
}
