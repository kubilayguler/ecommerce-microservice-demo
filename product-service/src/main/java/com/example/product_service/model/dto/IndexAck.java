package com.example.product_service.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class IndexAck {
    private String aggregateType;
    private String aggregateId;
    private String status;        // SUCCESS | FAILED
    private String error;
    private LocalDateTime at;
}
