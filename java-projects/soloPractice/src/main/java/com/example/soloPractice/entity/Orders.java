package com.example.soloPractice.entity;

import com.example.soloPractice.enums.Status;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Orders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private Integer quantity;

    @Enumerated
    private Status status = Status.CREATED;

}
