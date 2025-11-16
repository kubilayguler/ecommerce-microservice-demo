package com.example.price_service.service;

import com.example.price_service.mapper.PriceMapper;
import com.example.price_service.model.dto.PriceDto;
import com.example.price_service.kafka.PriceProducer;
import com.example.price_service.model.jpa.PriceEntity;
import com.example.price_service.repository.jpa.PriceJpaRepository;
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
public class PriceService {

    private final PriceJpaRepository jpaRepo;
    private final PriceProducer producer;
    private final PriceMapper mapper;

    public PriceDto create(String productId, PriceDto dto) {
        if (jpaRepo.existsById(productId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Stock already exists for productId: " + productId);
        }
        dto.setProductId(productId);
        PriceEntity entity = mapper.toEntity(dto);
        entity.setCreatedAt(LocalDateTime.now());

        PriceEntity saved = jpaRepo.save(entity);
        producer.sendPriceCreated(saved);

        return mapper.toDto(saved);
    }


    public PriceDto update(String productId, PriceDto dto) {
        PriceEntity existing = jpaRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Stock not found by productId: " + productId));

        mapper.updateEntityFromDto(dto, existing);
        existing.setUpdatedAt(LocalDateTime.now());

        PriceEntity saved = jpaRepo.save(existing);
        producer.sendPriceUpdated(saved);

        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public PriceDto getById(String productId) {
        PriceEntity entity = jpaRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Price not found by productId: " + productId));
        return mapper.toDto(entity);
    }

    public void delete(String productId) {
        PriceEntity entity = jpaRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Price not found by productId: " + productId));
        jpaRepo.delete(entity);
        producer.sendPriceDeleted(productId);
    }
}
