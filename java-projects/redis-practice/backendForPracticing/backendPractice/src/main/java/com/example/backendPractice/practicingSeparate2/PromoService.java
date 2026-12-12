package com.example.backendPractice.practicingSeparate2;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PromoService {

    private final Map<String, PromoDto> db = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;

    public PromoService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        db.put("JAVA2026", new PromoDto("JAVA2026", 20, 2));
    }

    

}
