package com.example.price_service.mapper;

import com.example.price_service.model.dto.PriceDto;
import com.example.price_service.model.jpa.PriceEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PriceMapper {
    public PriceEntity toEntity(PriceDto dto) {
        PriceEntity entity = new PriceEntity();

        entity.setProductId(dto.getProductId());
        entity.setPrice(dto.getPrice());

        return entity;
    }

    public PriceDto toDto(PriceEntity entity) {
        PriceDto dto = new PriceDto();

        dto.setProductId(entity.getProductId());
        dto.setPrice(entity.getPrice());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setDeletedAt(entity.getDeletedAt());

        return dto;
    }

    public void updateEntityFromDto(PriceDto dto, PriceEntity entity) {
        if (dto == null || entity == null) return;

        entity.setPrice(dto.getPrice());
        entity.setUpdatedAt(LocalDateTime.now());

    }


//        private ProductDocument toDocument(PriceDto dto) {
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
