package com.example.soloPractice.services;

import com.example.soloPractice.dto.ProductDto;
import com.example.soloPractice.dto.ProductRequest;
import com.example.soloPractice.entity.Product;
import com.example.soloPractice.repositories.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StringRedisTemplate redisTemplate;

    public ProductService(ProductRepository productRepository, StringRedisTemplate redisTemplate) {
        this.productRepository = productRepository;
        this.redisTemplate = redisTemplate;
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

    @Cacheable(value = "product", key = "#id")
    public ProductDto getProductById(Long id) {
        Optional<Product> optProduct = productRepository.findById(id);

        if (optProduct.isEmpty()) throw new NoSuchElementException("There is no product with id " + id);

        Product product = optProduct.get();

        return new ProductDto(product.getName(), product.getPrice(), product.getStock());
    }

    @CacheEvict(value = {"product", "products"}, allEntries = true)
    public ProductDto createProduct(ProductRequest request) {
        if (request == null) throw new IllegalArgumentException("There is no data");

        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

        productRepository.save(product);

        return new ProductDto(product.getName(), product.getPrice(), product.getStock());
    }

    @CacheEvict(value = {"product", "products"}, allEntries = true)
    public ProductDto updateProduct(Long id, ProductRequest productRequest) {
        Optional<Product> optProduct = productRepository.findById(id);

        if (optProduct.isEmpty()) throw new NoSuchElementException("There is no product with id " + id);

        Product product = optProduct.get();
        product.setName(productRequest.getName());
        product.setPrice(productRequest.getPrice());
        product.setStock(productRequest.getStock());
        productRepository.save(product);

        return new ProductDto(product.getName(), product.getPrice(), product.getStock());
    }

    public void registerView(Long id) {
        redisTemplate.opsForValue().increment("product_views:" + id);
    }

    public String getViews(Long id) {
        return redisTemplate.opsForValue().get("product_views:" + id);
    }

}
