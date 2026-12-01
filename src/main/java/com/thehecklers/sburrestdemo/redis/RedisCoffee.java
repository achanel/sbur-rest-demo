package com.thehecklers.sburrestdemo.redis;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.util.UUID;

/**
 * Кофе в Redis (глава 6).
 *
 * @RedisHash включает поддержку репозиториев Spring Data Redis: ключом становится
 * "coffees:&lt;id&gt;". Тот же класс используется и в template-подходе, где ключ
 * задаётся явно через RedisOperations.
 */
@RedisHash("coffees")
public class RedisCoffee {

    @Id
    private String id;
    private String name;

    protected RedisCoffee() {
        // for Redis and Jackson
    }

    RedisCoffee(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    RedisCoffee(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
