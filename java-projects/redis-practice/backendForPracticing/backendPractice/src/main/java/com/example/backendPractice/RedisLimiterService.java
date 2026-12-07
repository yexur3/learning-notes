package com.example.backendPractice;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RedisLimiterService {

    private final static int MAX_REQUESTS = 5;
    private final static Duration WINDOW = Duration.ofMinutes(1);

    private final StringRedisTemplate redisTemplate;

    public RedisLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(String clientId) {
        String key = "rateLimiter:" + clientId;

        Long currentRequest = redisTemplate.opsForValue().increment(key);

        if (currentRequest != null && currentRequest == 1){
            redisTemplate.expire(key, WINDOW);
        }

        return currentRequest != null && currentRequest <= MAX_REQUESTS;
    }

}
