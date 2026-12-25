package com.example.soloPractice.event;

import com.example.soloPractice.enums.Status;

import java.io.Serializable;

public record OrderEvent(Long orderId, Long productId, Integer quantity, Status status) implements Serializable {
}
