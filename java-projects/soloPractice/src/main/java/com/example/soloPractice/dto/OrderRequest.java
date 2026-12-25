package com.example.soloPractice.dto;

import com.example.soloPractice.enums.Status;
import lombok.Data;

@Data
public class OrderRequest {

    private Long productId;
    private Integer quantity;
    private Status status;

}
