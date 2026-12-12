package com.example.backendPractice.practicingSeparate;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventoryService {

    private final Map<Long, Integer> map = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;

    public InventoryService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        map.put(1L, 32);
        map.put(2L, 3);
    }

    public boolean reserveItem(Long itemId) {
        String key = "lock:item:" + itemId;

        String lockToken = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(key, lockToken, Duration.ofSeconds(5));

        if (Boolean.FALSE.equals(acquired)) {
            return false;
        }

        try {
            if (map.get(itemId) == null || map.get(itemId) == 0) {
                return false;
            }

            map.put(itemId, map.get(itemId) - 1);

            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        } finally {
            String currentToken = redisTemplate.opsForValue().get(key);
            if (lockToken.equals(currentToken)) {
                redisTemplate.delete(key);
            }
        }
    }

}
