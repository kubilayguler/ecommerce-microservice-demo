package com.example.price_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.example.price_service.repository.jpa")
@EntityScan(basePackages = "com.example.price_service.model")
public class PriceServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(PriceServiceApplication.class, args);
	}
}