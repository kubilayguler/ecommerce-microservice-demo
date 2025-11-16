package com.example.stock_service.kafka;

import com.example.stock_service.model.event.EventEnvelope;
import com.example.stock_service.model.jpa.StockEntity;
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

public class StockProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.stock-events}")
    private String stockTopic;

    public void sendStockCreated(StockEntity price) {
        send("STOCK_CREATED", price.getProductId(), price);
    }

    public void sendStockUpdated(StockEntity price) {
        send("STOCK_UPDATED", price.getProductId(), price);
    }

    public void sendStockDeleted(String productId) {
        send("STOCK_DELETED", productId, null);
    }

    // ortak gönderim
    private <T> void send(String type, String productId, T payload) {
        EventEnvelope<T> event = new EventEnvelope<>(
                type,
                generateEventId(),           // eventId
                productId,                 // productId / aggregateId
                payload,             // payload
                Instant.now()
        );
        kafkaTemplate.send(stockTopic, productId, event);
        log.info("Kafka event sent: type={}, productId={}", type, productId);
    }

    private String generateEventId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

}
