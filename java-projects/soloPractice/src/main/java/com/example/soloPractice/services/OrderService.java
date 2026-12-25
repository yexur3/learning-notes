package com.example.soloPractice.services;

import com.example.soloPractice.dto.OrderRequest;
import com.example.soloPractice.entity.Orders;
import com.example.soloPractice.enums.Status;
import com.example.soloPractice.event.OrderEvent;
import com.example.soloPractice.repositories.OrdersRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class OrderService {

    private final OrdersRepository ordersRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderService(OrdersRepository ordersRepository, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.ordersRepository = ordersRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Long createOrder(OrderRequest orderRequest) {
        if (orderRequest == null) throw new IllegalArgumentException("There is no data in request");

        Orders orders = new Orders();
        orders.setQuantity(orderRequest.getQuantity());
        orders.setStatus(Status.CREATED);
        orders.setProductId(orderRequest.getProductId());
        ordersRepository.save(orders);

        OrderEvent orderEvent = new OrderEvent(orders.getId(), orders.getProductId(), orders.getQuantity(), orders.getStatus());

        kafkaTemplate.send("order-events", orderEvent.orderId().toString(), orderEvent);

        return orderEvent.orderId();
    }

    public Status getStatusOfOrder(Long orderId) {
        Optional<Orders> orderOpt = ordersRepository.findById(orderId);

        if (orderOpt.isEmpty()) throw new NoSuchElementException("There is no order with id " + orderId);

        Orders orders = orderOpt.get();

        return orders.getStatus();
    }

}
