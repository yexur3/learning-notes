package com.example.demo.service;

import com.example.demo.dto.ProductDto;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Cacheable(value = "products", key = "#id")
    public ProductDto getProductById(Long id){
        simulateSlowDatabaseQuery();
        return new ProductDto(id, "Monitor", 350.0);
    }

    @CachePut(value = "products", key = "#product.id()")
    public ProductDto updateProduct(ProductDto product) {
        return product;
    }

    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
    }

    public void simulateSlowDatabaseQuery() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

}
