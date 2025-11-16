package com.example.product_service.controller;

import com.example.product_service.model.dto.ProductDto;
import com.example.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v2/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @PostMapping
    public ProductDto create(@RequestBody ProductDto productDto) {
        return service.create(productDto);
    }

    @PutMapping("/{id}")
    public ProductDto updateById(@PathVariable String id, @RequestBody ProductDto productDto) {
        return service.update(id, productDto);
    }

    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable String id) {
        return service.getById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
