package com.thehecklers.sburrestdemo.redis;

import com.thehecklers.sburrestdemo.CoffeeRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Вторая половина главы 6: тот же Redis, но через репозиторий Spring Data,
 * без RedisTemplate. Ключи получаются вида "coffees:&lt;id&gt;" из @RedisHash.
 */
@RestController
@RequestMapping("/redis/coffees")
class RedisCoffeeController {

    private final RedisCoffeeRepository coffees;

    RedisCoffeeController(RedisCoffeeRepository coffees) {
        this.coffees = coffees;
    }

    @GetMapping
    List<RedisCoffee> getCoffees() {
        return coffees.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<RedisCoffee> getCoffeeById(@PathVariable String id) {
        return coffees.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RedisCoffee postCoffee(@RequestBody CoffeeRequest request) {
        return coffees.save(new RedisCoffee(request.name()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCoffee(@PathVariable String id) {
        coffees.findById(id).ifPresent(coffees::delete);
    }
}
