package com.example.soloPractice.config;

import com.example.soloPractice.dto.ProductDto;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.List;

@Configuration
public class CacheConfig {

    @Bean
    RedisCacheManagerBuilderCustomizer cacheCustomizer(ObjectMapper mapper) {
        JavaType listType = mapper.getTypeFactory()
                .constructCollectionType(List.class, ProductDto.class);

        return builder -> builder
                .withCacheConfiguration("products", config(Duration.ofMinutes(1),
                        new JacksonJsonRedisSerializer<>(mapper, listType)))
                .withCacheConfiguration("event", config(Duration.ofMinutes(5),
                        new JacksonJsonRedisSerializer<>(mapper, listType)));
    }

    private RedisCacheConfiguration config(Duration ttl, RedisSerializer<?> serializer) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }

}
