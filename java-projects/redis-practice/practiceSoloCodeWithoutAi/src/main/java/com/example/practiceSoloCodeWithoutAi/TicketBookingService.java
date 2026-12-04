package com.example.practiceSoloCodeWithoutAi;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class TicketBookingService {

    private final StringRedisTemplate redisTemplate;

    public TicketBookingService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean bookLastTicket(Long movieId){
        String lockKey = "lock:movie:" + movieId;

        String lockToken = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockToken, Duration.ofSeconds(10));

        if (Boolean.FALSE.equals(acquired)) {
            return false;
        }

        try {
            Thread.sleep(4000);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            String currentToken = redisTemplate.opsForValue().get(lockKey);
            if (lockToken.equals(currentToken)) {
                redisTemplate.delete(lockKey);
            }
        }
    }

}
