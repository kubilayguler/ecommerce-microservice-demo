package com.example.product_service.service;

import ch.qos.logback.core.boolex.EventEvaluator;
import com.example.product_service.mapper.ProductMapper;
import com.example.product_service.model.IndexStatus;
import com.example.product_service.model.dto.ProductDto;
import com.example.product_service.kafka.ProductProducer;
import com.example.product_service.model.event.EventEnvelope;
import com.example.product_service.model.jpa.OutboxEventEntity;
import com.example.product_service.model.jpa.ProductEntity;
import com.example.product_service.repository.jpa.OutboxRepository;
import com.example.product_service.repository.jpa.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductJpaRepository jpaRepo;
    private final ProductProducer producer;
    private final ProductMapper mapper;
    private final OutboxRepository outboxRepository;

    @Transactional
    public ProductDto create(ProductDto dto) {
        dto.setId(generateUUID());
        dto.setIndexStatus(IndexStatus.PENDING.getValue());

        // psql create
        ProductEntity saved = jpaRepo.save(mapper.toEntity(dto));

        // outbox event
        OutboxEventEntity event = new OutboxEventEntity();
        event.setAggregateId(saved.getId());
        event.setAggregateType("PRODUCT");
        event.setEventType("PRODUCT_CREATED");
        event.setPayload(mapper.toJson(saved));
        outboxRepository.save(event);

        return mapper.toDto(saved);
    }


    public ProductDto update(String id, ProductDto dto) {
        ProductEntity existing = jpaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found by id: " + id));

        mapper.updateEntityFromDto(dto, existing);
        existing.setUpdatedAt(LocalDateTime.now());
        ProductEntity saved = jpaRepo.save(existing);

        OutboxEventEntity event = new OutboxEventEntity();
        event.setAggregateId(saved.getId());
        event.setAggregateType("PRODUCT");
        event.setEventType("PRODUCT_UPDATED");
        event.setPayload(mapper.toJson(saved));
        outboxRepository.save(event);

        return mapper.toDto(saved);
    }


    @Transactional(readOnly = true)
    public ProductDto getById(String id) {
        ProductEntity entity = jpaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found by id: " + id));
        return mapper.toDto(entity);
    }

    public void delete(String id) {
        ProductEntity entity = jpaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found by id: " + id));
        jpaRepo.delete(entity);

        OutboxEventEntity event = new OutboxEventEntity();
        event.setAggregateId(id);
        event.setAggregateType("PRODUCT");
        event.setEventType("PRODUCT_DELETED");
        event.setPayload(null);
        outboxRepository.save(event);
    }


    private String generateUUID () {
        return UUID.randomUUID().toString().replace("-", "").substring(0,15);
    }
}
