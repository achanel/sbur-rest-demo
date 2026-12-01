package com.thehecklers.sburrestdemo.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Template-подход из главы 6: RedisOperations с JSON-значениями и строковыми ключами.
 * Используется в RedisCoffeeTemplateController, пока репозиторий Redis не подключён.
 */
@Configuration
class RedisCoffeeConfig {

    @Bean
    RedisOperations<String, RedisCoffee> redisOperations(RedisConnectionFactory factory) {
        RedisTemplate<String, RedisCoffee> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setDefaultSerializer(new JacksonJsonRedisSerializer<>(RedisCoffee.class));
        template.setKeySerializer(new StringRedisSerializer());
        return template;
    }
}
