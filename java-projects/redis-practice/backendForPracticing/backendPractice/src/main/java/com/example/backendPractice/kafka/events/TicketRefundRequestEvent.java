package com.example.backendPractice.kafka.events;

import java.time.Instant;

public record TicketRefundRequestEvent(String refundUuid, Long eventId, String userId, Double amount, Instant requestedAt) {
}
