package com.example.price_service.repository.jpa;

import com.example.price_service.model.jpa.PriceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceJpaRepository extends JpaRepository<PriceEntity, String> {

}

