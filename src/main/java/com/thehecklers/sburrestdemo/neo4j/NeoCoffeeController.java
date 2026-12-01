package com.thehecklers.sburrestdemo.neo4j;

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
 * Repository-based сервис на Neo4j из главы 6.
 */
@RestController
@RequestMapping("/neo/coffees")
class NeoCoffeeController {

    private final NeoCoffeeRepository coffees;

    NeoCoffeeController(NeoCoffeeRepository coffees) {
        this.coffees = coffees;
    }

    @GetMapping
    List<NeoCoffee> getCoffees() {
        return coffees.findAll();
    }

    @GetMapping("/{id}")
    ResponseEntity<NeoCoffee> getCoffeeById(@PathVariable String id) {
        return coffees.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NeoCoffee postCoffee(@RequestBody CoffeeRequest request) {
        return coffees.save(new NeoCoffee(request.name()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCoffee(@PathVariable String id) {
        coffees.findById(id).ifPresent(coffees::delete);
    }
}
