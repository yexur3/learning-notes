package com.example.backendPractice.controller;

import com.example.backendPractice.kafka.configs.RefundsTopicConfig;
import com.example.backendPractice.kafka.events.TicketRefundRequestEvent;
import com.example.backendPractice.service.RefundService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/refunds")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping
    public ResponseEntity<?> receiveRefund(@RequestBody Long eventId, @RequestBody String userId, @RequestBody Double amount) {
        if (!refundService.isAllowed(userId)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        refundService.sendRefund(eventId, userId, amount);

        return ResponseEntity.ok("Refund created successfully");
    }

}
