package com.example.soloPractice.services;

import com.example.soloPractice.dto.ProductDto;
import com.example.soloPractice.entity.Product;
import com.example.soloPractice.repositories.ProductRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Cacheable(value = "products")
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(product -> new ProductDto(
                        product.getName(),
                        product.getPrice(),
                        product.getStock()
                )).toList();
    }



}
