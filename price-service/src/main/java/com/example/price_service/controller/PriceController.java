package com.example.price_service.controller;

import com.example.price_service.model.dto.PriceDto;
import com.example.price_service.service.PriceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService service;

    @PostMapping("/{productId}")
    public PriceDto create(@PathVariable String productId,@RequestBody PriceDto priceDto) {
        return service.create(productId, priceDto);
    }

    @PutMapping("/{productId}")
    public PriceDto updateById(@PathVariable String productId, @RequestBody PriceDto priceDto) {
        return service.update(productId, priceDto);
    }

    @GetMapping("/{id}")
    public PriceDto getById(@PathVariable String id) {
        return service.getById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
