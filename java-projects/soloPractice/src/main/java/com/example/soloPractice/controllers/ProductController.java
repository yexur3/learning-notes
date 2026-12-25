package com.example.soloPractice.controllers;

import com.example.soloPractice.dto.ProductDto;
import com.example.soloPractice.dto.ProductRequest;
import com.example.soloPractice.services.ProductService;
import com.example.soloPractice.services.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final RateLimiter rateLimiter;

    public ProductController(ProductService productService, RateLimiter rateLimiter) {
        this.productService = productService;
        this.rateLimiter = rateLimiter;
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts(@RequestHeader String clientId) {
        if(!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        ProductDto dto = productService.getProductById(id);
        productService.registerView(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}/views")
    public ResponseEntity<String> getProductViews(@PathVariable Long id, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        return ResponseEntity.ok(productService.getViews(id));
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        return ResponseEntity.ok(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

}
