package com.example.product_service.kafka;

import com.example.product_service.model.dto.ProductDto;
import com.example.product_service.model.event.EventEnvelope;
import com.example.product_service.model.jpa.ProductEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor

public class ProductProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.product-events}")
    private String productTopic;

    public void sendProductCreated(ProductEntity product) {
        send("PRODUCT_CREATED", product.getId(), product);
    }

    public void sendProductUpdated(ProductEntity product) {
        send("PRODUCT_UPDATED", product.getId(), product);
    }

    public void sendProductDeleted(String productId) {
        send("PRODUCT_DELETED", productId, null);
    }

    // ortak gönderim
    public <T> void send(String type, String productId, T payload) {
        EventEnvelope<T> event = new EventEnvelope<>(
                type,
                generateEventId(),           // eventId
                productId,                 // productId / aggregateId
                payload,             // payload
                Instant.now()
        );
        kafkaTemplate.send(productTopic, productId, event);
        log.info("Kafka event sent: type={}, productId={}", type, productId);
    }

    private String generateEventId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

}
