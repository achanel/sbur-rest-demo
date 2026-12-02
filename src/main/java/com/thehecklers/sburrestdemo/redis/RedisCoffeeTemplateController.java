package com.thehecklers.sburrestdemo.redis;

import com.thehecklers.sburrestdemo.CoffeeRequest;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * Первая половина главы 6: сервис на RedisTemplate (RedisOperations), без репозитория.
 * В книге template-сервис жил в отдельном приложении и мог писать ключи как есть.
 * Здесь в одном Redis рядом лежат хэши репозитория ("coffees:&lt;id&gt;"), поэтому
 * template-ключи получают свой префикс — иначе opsForValue() наткнётся на hash
 * и вернёт ошибку WRONGTYPE.
 *
 * Упрощение из книги: список читается через KEYS, который блокирует Redis на время
 * обхода. Для учебного примера это допустимо, в реальном сервисе нужен SCAN.
 */
@RestController
@RequestMapping("/redis/template/coffees")
class RedisCoffeeTemplateController {

    private static final String KEY_PREFIX = "template-coffee:";

    private final RedisOperations<String, RedisCoffee> redis;

    RedisCoffeeTemplateController(RedisOperations<String, RedisCoffee> redis) {
        this.redis = redis;
    }

    @GetMapping
    List<RedisCoffee> getCoffees() {
        return redis.keys(KEY_PREFIX + "*").stream()
                .map(key -> redis.opsForValue().get(key))
                .filter(Objects::nonNull)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RedisCoffee postCoffee(@RequestBody CoffeeRequest request) {
        RedisCoffee coffee = new RedisCoffee(request.name());
        redis.opsForValue().set(KEY_PREFIX + coffee.getId(), coffee);
        return coffee;
    }
}
