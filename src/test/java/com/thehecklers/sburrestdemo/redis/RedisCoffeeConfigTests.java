package com.thehecklers.sburrestdemo.redis;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import static org.assertj.core.api.Assertions.assertThat;

class RedisCoffeeConfigTests {

    @Test
    @SuppressWarnings("unchecked")
    void redisOperationsUsesJsonValuesAndStringKeys() {
        RedisOperations<String, RedisCoffee> operations =
                new RedisCoffeeConfig().redisOperations(new LettuceConnectionFactory());

        assertThat(operations).isInstanceOf(RedisTemplate.class);
        RedisTemplate<String, RedisCoffee> template = (RedisTemplate<String, RedisCoffee>) operations;
        assertThat(template.getKeySerializer()).isInstanceOf(StringRedisSerializer.class);
        assertThat(template.getDefaultSerializer()).isInstanceOf(JacksonJsonRedisSerializer.class);
    }

    @Test
    void jacksonSerializerRoundTripsCoffee() {
        JacksonJsonRedisSerializer<RedisCoffee> serializer =
                new JacksonJsonRedisSerializer<>(RedisCoffee.class);

        RedisCoffee coffee = new RedisCoffee("id-1", "Café Cereza");
        RedisCoffee deserialized = serializer.deserialize(serializer.serialize(coffee));

        assertThat(deserialized)
                .usingRecursiveComparison()
                .isEqualTo(coffee);
    }
}
