package com.thehecklers.sburrestdemo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.stream.Stream;

/**
 * Начальные сорта кофе для H2 из главы 4.
 *
 * Вынесено из SburrestdemoApplication в отдельную @Configuration: @WebMvcTest
 * отфильтровывает такие конфигурации, поэтому MVC-срезам больше не нужен бин
 * JPA-репозитория только ради прогрева базы.
 */
@Configuration
class CoffeeSeeder {

    @Bean
    CommandLineRunner seedCoffees(CoffeeRepository coffees) {
        return args -> {
            if (coffees.count() == 0) {
                coffees.saveAll(Stream.of(
                                "Café Cereza",
                                "Café Ganador",
                                "Café Lareño",
                                "Café Três Pontas")
                        .map(Coffee::new)
                        .toList());
            }
        };
    }
}
