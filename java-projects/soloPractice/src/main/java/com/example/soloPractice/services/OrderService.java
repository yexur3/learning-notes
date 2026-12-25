package com.example.soloPractice.services;

import com.example.soloPractice.dto.OrderRequest;
import com.example.soloPractice.entity.Order;
import com.example.soloPractice.enums.Status;
import com.example.soloPractice.event.OrderEvent;
import com.example.soloPractice.repositories.OrderRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<Long, OrderEvent> kafkaTemplate;

    public OrderService(OrderRepository orderRepository, KafkaTemplate<Long, OrderEvent> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Long createOrder(OrderRequest orderRequest) {
        if (orderRequest == null) throw new IllegalArgumentException("There is no data in request");

        Order order = new Order();
        order.setQuantity(orderRequest.getQuantity());
        order.setStatus(Status.CREATED);
        order.setProductId(orderRequest.getProductId());
        orderRepository.save(order);

        OrderEvent orderEvent = new OrderEvent(order.getId(), order.getProductId(), order.getQuantity(), order.getStatus());

        kafkaTemplate.send("order_events", orderEvent.orderId(), orderEvent);

        return orderEvent.orderId();
    }

    public Status getStatusOfOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isEmpty()) throw new NoSuchElementException("There is no order with id " + orderId);

        Order order = orderOpt.get();

        return order.getStatus();
    }

}
