package com.example.soloPractice.controllers;

import com.example.soloPractice.dto.OrderRequest;
import com.example.soloPractice.services.OrderService;
import com.example.soloPractice.services.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final RateLimiter rateLimiter;

    public OrderController(OrderService orderService, RateLimiter rateLimiter) {
        this.orderService = orderService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderStatus(@PathVariable Long orderId, @RequestHeader String clientId) {
        if (!rateLimiter.isAllowed(clientId)) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Too many requests. Try again later");

        return ResponseEntity.ok(orderService.getStatusOfOrder(orderId));
    }

}
