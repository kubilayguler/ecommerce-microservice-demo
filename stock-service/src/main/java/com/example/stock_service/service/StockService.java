package com.example.stock_service.service;

import com.example.stock_service.mapper.StockMapper;
import com.example.stock_service.model.dto.StockDto;
import com.example.stock_service.kafka.StockProducer;
import com.example.stock_service.model.jpa.StockEntity;
import com.example.stock_service.repository.jpa.StockJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StockService {

    private final StockJpaRepository jpaRepo;
    private final StockProducer producer;
    private final StockMapper mapper;

    public StockDto create(String productId, StockDto dto) {
        if (jpaRepo.existsById(productId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Stock already exists for productId: " + productId);
        }
        dto.setProductId(productId);
        StockEntity entity = mapper.toEntity(dto);
        entity.setCreatedAt(LocalDateTime.now());

        StockEntity saved = jpaRepo.save(entity);
        producer.sendStockCreated(saved);

        return mapper.toDto(saved);
    }


    public StockDto update(String productId, StockDto dto) {
        StockEntity existing = jpaRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Stock not found by productId: " + productId));

        mapper.updateEntityFromDto(dto, existing);
        existing.setUpdatedAt(LocalDateTime.now());

        StockEntity saved = jpaRepo.save(existing);
        producer.sendStockUpdated(saved);

        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public StockDto getById(String productId) {
        StockEntity entity = jpaRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Stock not found by productId: " + productId));
        return mapper.toDto(entity);
    }

    public void delete(String productId) {
        StockEntity entity = jpaRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Stock not found by productId: " + productId));
        jpaRepo.delete(entity);
        producer.sendStockDeleted(productId);
    }
}
