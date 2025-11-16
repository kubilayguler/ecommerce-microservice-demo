package com.example.stock_service.controller;

import com.example.stock_service.model.dto.StockDto;
import com.example.stock_service.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v2/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService service;

    // POST /v2/stocks/{productId}
    @PostMapping("/{productId}")
    public StockDto create(@PathVariable String productId, @RequestBody StockDto stockDto) {
        return service.create(productId, stockDto);
    }

    // PUT /v2/stocks/{productId}
    @PutMapping("/{productId}")
    public StockDto updateById(@PathVariable String productId, @RequestBody StockDto stockDto) {
        return service.update(productId, stockDto);
    }

    @GetMapping("/{id}")
    public StockDto getById(@PathVariable String id) {
        return service.getById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
