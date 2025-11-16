package com.example.product_service.repository.jpa;

import com.example.product_service.model.jpa.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, String> {

}

