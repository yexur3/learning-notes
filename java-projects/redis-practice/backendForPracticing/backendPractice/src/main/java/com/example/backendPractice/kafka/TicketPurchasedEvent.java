package com.example.backendPractice.kafka;

import java.time.Instant;

public record TicketPurchasedEvent(Long eventId,
                                   String eventUuid,
                                   String eventTitle,
                                   String userId,
                                   double price,
                                   Instant purchasedAt) {}