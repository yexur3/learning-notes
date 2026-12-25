package com.example.soloPractice.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public record ProductDto(String name, BigDecimal price, Integer stock) implements Serializable {
}
