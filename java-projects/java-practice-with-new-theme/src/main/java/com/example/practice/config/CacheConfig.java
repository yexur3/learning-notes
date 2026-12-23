package com.example.practice.config;

import com.example.practice.dto.EventDto;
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
                .constructCollectionType(List.class, EventDto.class);

        return builder -> builder
                .withCacheConfiguration("events", config(Duration.ofMinutes(1),
                        new JacksonJsonRedisSerializer<>(mapper, listType)))
                .withCacheConfiguration("event", config(Duration.ofMinutes(10),
                        new JacksonJsonRedisSerializer<>(mapper, EventDto.class)));
    }

    private RedisCacheConfiguration config(Duration ttl, RedisSerializer<?> serializer){
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(ttl)
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
    }

}
