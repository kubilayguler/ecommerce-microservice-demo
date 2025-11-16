package com.example.product_service.service;

import com.example.product_service.kafka.ProductProducer;
import com.example.product_service.model.jpa.OutboxEventEntity;
import com.example.product_service.repository.jpa.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxService {

    private final OutboxRepository outboxRepo;
    private final ProductProducer producer;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 60000) // 60 saniyede bir
    @Transactional
    public void processOutbox() {
        List<OutboxEventEntity> events = outboxRepo.findTop50ByStatusOrderByCreatedAtAsc("NEW");
        log.debug("Outbox fetched {} events with status NEW", events.size());

        for (OutboxEventEntity event : events) {
            try {
                // payloadı (json/string) objecte çeviriyoruz
                Object payload = objectMapper.readValue(event.getPayload(), Object.class);

                // kafkaya gönder
                producer.send(event.getEventType(), event.getAggregateId(), payload);

                // başarılı status SENT // başarısız exception status FAILED
                event.setStatus("SENT");
                outboxRepo.save(event);
                log.info("Outbox event sent successfully: {}", event.getId());

            } catch (Exception e) {
                log.error("Outbox event send failed: {}", event.getId(), e);
                event.setStatus("FAILED");
                outboxRepo.save(event);
            }
        }
    }
}
