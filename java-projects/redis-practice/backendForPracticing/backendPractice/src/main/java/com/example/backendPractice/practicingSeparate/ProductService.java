package com.example.backendPractice.practicingSeparate;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ProductService {

    public final Map<Long, ProductDto> db = new HashMap<>();

    public ProductService () {
        db.put(1L, new ProductDto(1L, "apple", 20.0));
        db.put(2L, new ProductDto(2L, "banana", 15.9));
        db.put(3L, new ProductDto(3L, "cherry", 13.5));
    }

    @Cacheable(value = "products", key = "#id")
    public ProductDto getById(Long id) {
        ProductDto dto = db.get(id);

        if (dto != null) {
            return dto;
        }

        return null;
    }

    @CachePut(value = "products", key = "#id")
    public ProductDto updatePrice(Long id, double price) {
        ProductDto productDto = db.get(id);

        if (productDto == null) {
            return null;
        }

        ProductDto dto = new ProductDto(productDto.id(), productDto.name(), price);
        db.put(id, dto);
        return dto;
    }

    

}
