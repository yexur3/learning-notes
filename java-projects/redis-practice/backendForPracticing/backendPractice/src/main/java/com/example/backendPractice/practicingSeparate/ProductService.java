package com.example.backendPractice.practicingSeparate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductService {

    private final Map<Long, ProductDto> db = new ConcurrentHashMap<>();
    private final ProductService productService;

    @Autowired
    public ProductService (@Lazy ProductService self) {
        db.put(1L, new ProductDto(1L, "apple", 20.0));
        db.put(2L, new ProductDto(2L, "banana", 15.9));
        db.put(3L, new ProductDto(3L, "cherry", 13.5));
        this.productService = self;
    }

    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public ProductDto getById(Long id) {
        ProductDto dto = db.get(id);

        if (dto != null) {
            return dto;
        }

        return null;
    }

    @CachePut(value = "products", key = "#id", unless = "#result == null")
    public ProductDto updatePrice(Long id, double price) {
        ProductDto productDto = productService.getById(id);

        if (productDto == null) {
            return null;
        }

        ProductDto dto = new ProductDto(productDto.id(), productDto.name(), price);
        db.put(id, dto);
        return dto;
    }

    public ProductDto getWithDiscount(Long id) {
        ProductDto productDto = productService.getById(id);

        if (productDto == null) {
            return null;
        }

        ProductDto dto = new ProductDto(productDto.id(), productDto.name(), productDto.price() * 0.9);
        return dto;
    }

}
