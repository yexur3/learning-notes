package com.example.backendPractice.practicingSeparate;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimiterService {

    private static final int MAX_REQUESTS = 3;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private final StringRedisTemplate redisTemplate;

    public RateLimiterService (StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(String userId) {
        String key = "rate_limit:" + userId;

        Long currentRequest = redisTemplate.opsForValue().increment(key);

        if (currentRequest != null && currentRequest == 1) {
            redisTemplate.expire(key, WINDOW);
        }

        return currentRequest != null && currentRequest <= MAX_REQUESTS;
    }

}
