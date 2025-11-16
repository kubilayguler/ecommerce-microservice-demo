package com.example.price_service.kafka;

import com.example.price_service.model.event.EventEnvelope;
import com.example.price_service.model.jpa.PriceEntity;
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

public class PriceProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.price-events}")
    private String priceTopic;

    public void sendPriceCreated(PriceEntity price) {
        send("PRICE_CREATED", price.getProductId(), price);
    }

    public void sendPriceUpdated(PriceEntity price) {
        send("PRICE_UPDATED", price.getProductId(), price);
    }

    public void sendPriceDeleted(String productId) {
        send("PRICE_DELETED", productId, null);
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
        kafkaTemplate.send(priceTopic, productId, event);
        log.info("Kafka event sent: type={}, productId={}", type, productId);
    }

    private String generateEventId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

}
