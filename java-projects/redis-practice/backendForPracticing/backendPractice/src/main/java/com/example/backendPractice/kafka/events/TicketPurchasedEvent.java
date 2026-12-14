package com.example.backendPractice.kafka.events;

import java.time.Instant;

public record TicketPurchasedEvent(Long eventId,
                                   String eventUuid,
                                   String eventTitle,
                                   String userId,
                                   Double price,
                                   Instant purchasedAt) {}