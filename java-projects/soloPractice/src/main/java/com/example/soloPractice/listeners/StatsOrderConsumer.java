package com.example.soloPractice.listeners;

import com.example.soloPractice.entity.Orders;
import com.example.soloPractice.entity.ProcessedEvent;
import com.example.soloPractice.entity.Product;
import com.example.soloPractice.enums.Status;
import com.example.soloPractice.event.OrderEvent;
import com.example.soloPractice.repositories.OrdersRepository;
import com.example.soloPractice.repositories.ProcessedEventRepository;
import com.example.soloPractice.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class StatsOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(StatsOrderConsumer.class);
    private final OrdersRepository ordersRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ProductRepository productRepository;

    public StatsOrderConsumer(OrdersRepository ordersRepository, ProcessedEventRepository processedEventRepository,
                              ProductRepository productRepository) {
        this.ordersRepository = ordersRepository;
        this.processedEventRepository = processedEventRepository;
        this.productRepository = productRepository;
    }

    @KafkaListener(topics = "order-events", groupId = "stock")
    public void handleStats(OrderEvent event) {
        String key = "stock:" + event.orderId() + ":" + event.status();

        if (processedEventRepository.existsById(key)) {
            log.info("Stock: Repeat, skip {}", key);
            return;
        }

        Optional<Product> optProduct = productRepository.findById(event.productId());
        Optional<Orders> optOrders = ordersRepository.findById(event.orderId());

        if (optProduct.isEmpty()) throw new NoSuchElementException("There is no product with id " + event.productId());
        if (optOrders.isEmpty()) throw new NoSuchElementException("There is no order with id " + event.orderId());

        Orders orders = optOrders.get();
        Product product = optProduct.get();

        if (product.getStock() - event.quantity() < 0) {
            orders.setStatus(Status.REJECTED);

            ordersRepository.save(orders);

            log.info("Stock: Too much quantity in order {}, status {}", orders.getId(), orders.getStatus());

            return;
        }

        product.setStock(product.getStock() - event.quantity());
        orders.setStatus(Status.CONFIRMED);
        ordersRepository.save(orders);
        productRepository.save(product);

        log.info("Stock: Order successful {} {}", orders.getId(), orders.getStatus());
        processedEventRepository.save(new ProcessedEvent(key));
    }

}
