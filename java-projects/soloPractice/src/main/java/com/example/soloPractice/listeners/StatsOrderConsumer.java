package com.example.soloPractice.listeners;

import com.example.soloPractice.entity.Order;
import com.example.soloPractice.entity.ProcessedEvent;
import com.example.soloPractice.enums.Status;
import com.example.soloPractice.event.OrderEvent;
import com.example.soloPractice.repositories.OrderRepository;
import com.example.soloPractice.repositories.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class StatsOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(StatsOrderConsumer.class);
    private final OrderRepository orderRepository;
    private final ProcessedEventRepository processedEventRepository;

    public StatsOrderConsumer(OrderRepository orderRepository, ProcessedEventRepository processedEventRepository) {
        this.orderRepository = orderRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @KafkaListener(topics = "order-events", groupId = "stock")
    public void handleStats(OrderEvent event) {
        String key = "stock:" + event.orderId() + ":" + event.status();

        if (processedEventRepository.existsById(key)) {
            log.info("Stock: Repeat, skip {}", key);
        }

        Optional<Order> optOrder = orderRepository.findById(event.orderId());

        if (optOrder.isEmpty()) throw new NoSuchElementException("There is no order with id " + event.orderId());

        Order order = optOrder.get();

        if (order.getQuantity() - event.quantity() < 0) {
            order.setStatus(Status.REJECTED);

            orderRepository.save(order);

            log.info("Stock: Too much quantity in order {}, status {}", order.getId(), order.getStatus());

            return;
        }

        order.setQuantity(order.getQuantity() - event.quantity());
        order.setStatus(Status.CONFIRMED);
        orderRepository.save(order);

        log.info("Stock: Order successful {} {}", order.getId(), order.getStatus());
        processedEventRepository.save(new ProcessedEvent(key));
    }

}
