package com.example.backendPractice.practicingSeparate2;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PromoService {

    private final Map<String, PromoDto> db = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;
    private final PromoService promoService;

    public PromoService(StringRedisTemplate redisTemplate, @Lazy PromoService promoService) {
        this.redisTemplate = redisTemplate;
        this.promoService = promoService;
        db.put("JAVA2026", new PromoDto("JAVA2026", 20, 2));
    }

    @Cacheable(value = "promos", key = "#code", unless = "#result == null")
    public PromoDto getPromo(String code) {
        PromoDto dto = db.get(code);

        if (dto == null) {
            return null;
        }

        return dto;
    }

    @CachePut(value = "promos", key = "#code", unless = "#result == null")
    public PromoDto updateUses(String code) {
        PromoDto dto = promoService.getPromo(code);

        if (dto == null) return null;

        PromoDto newDto = new PromoDto(code, dto.discountPercent(), dto.remainingUses() - 1);

        db.put(code, newDto);
        return newDto;
    }

    public String activatePromo(String userId, String code) {
        String userKey = "rate_limit:" + userId;
        String lockKey = "lock:promo:" + code;

        String lockToken = UUID.randomUUID().toString();

        Long currentRequest = redisTemplate.opsForValue().increment(userKey);

        if (currentRequest == null) return null;

        if (currentRequest == 1) {
            redisTemplate.expire(userKey, Duration.ofMinutes(1));
        }

        if (currentRequest > 2) {
            return "TO_MANY_REQUESTS";
        }

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, lockToken, Duration.ofSeconds(5));

        if (!Boolean.TRUE.equals(acquired)) {
            return "LOCKED";
        }

        try {
            if (db.get(code) == null || db.get(code).remainingUses() <= 0) {
                return "INVALID_OR_EXPIRED";
            }

            promoService.updateUses(code);

            redisTemplate.opsForZSet().incrementScore("promos:popular", code, 1);

            return "SUCCESS";
        } catch (Exception e) {
            e.printStackTrace();
            return "SOMETHING_HAPPENED";
        } finally {
            String currentToken = redisTemplate.opsForValue().get(lockKey);
            if (lockToken.equals(currentToken)){
                redisTemplate.delete(lockKey);
            }
        }
    }

}
