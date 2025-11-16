package com.example.stock_service.repository.jpa;

import com.example.stock_service.model.jpa.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockJpaRepository extends JpaRepository<StockEntity, String> {

}

