package com.example.backendPractice.controller;

import com.example.backendPractice.dto.RequestRefundDto;
import com.example.backendPractice.service.RefundService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/refunds")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping
    public ResponseEntity<?> receiveRefund(@RequestBody RequestRefundDto dto) {
        if (!refundService.isAllowed(dto.getUserId())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many requests. Try again later");
        }

        refundService.sendRefund(dto.getEventId(), dto.getUserId(), dto.getAmount());

        return ResponseEntity.ok("Refund created successfully");
    }

}
