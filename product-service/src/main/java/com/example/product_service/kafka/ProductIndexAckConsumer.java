package com.example.product_service.kafka;

import com.example.product_service.model.IndexStatus;
import com.example.product_service.model.dto.IndexAck;
import com.example.product_service.repository.jpa.ProductJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductIndexAckConsumer {

    private final ProductJpaRepository jpaRepo;
    private final ObjectMapper mapper;

    @KafkaListener(topics = "${kafka.topics.index-acks}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consume(String message) throws Exception {
        IndexAck ack = mapper.readValue(message, IndexAck.class);
        if (!"PRODUCT".equals(ack.getAggregateType())) return;
        jpaRepo.findById(ack.getAggregateId()).ifPresent(product -> {
            product.setIndexStatus("SUCCESS".equalsIgnoreCase(ack.getStatus())
                    ? IndexStatus.SUCCESS.getValue()
                    : IndexStatus.FAILED.getValue());
            jpaRepo.save(product);
            log.info("Updated product {} index status to {}", product.getId(), product.getIndexStatus());
        });
    }
}

