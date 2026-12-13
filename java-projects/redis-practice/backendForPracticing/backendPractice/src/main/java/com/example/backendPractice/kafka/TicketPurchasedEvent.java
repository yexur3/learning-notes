package com.example.backendPractice.kafka;

import java.time.Instant;

public record TicketPurchasedEvent(Long eventId,
                                   String eventTitle,
                                   String userId,
                                   Instant purchasedAt) {}