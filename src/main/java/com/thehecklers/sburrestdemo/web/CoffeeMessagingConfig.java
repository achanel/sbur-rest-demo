package com.thehecklers.sburrestdemo.web;

import com.thehecklers.sburrestdemo.CoffeeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Обмен сообщениями из главы 7 на Spring Cloud Stream.
 *
 * В книге producer живёт в приложении planefinder, а consumer — в
 * aircraft-positions. Здесь оба приложения объединены в одно: supplier
 * каждые несколько секунд публикует список кофе из H2 в RabbitMQ,
 * consumer получает его обратно и передаёт в WebSocket-рассылку.
 *
 * Выключено по умолчанию, чтобы приложение и тесты запускались без брокера.
 * Включается профилем messaging, когда RabbitMQ из docker-compose.yml уже
 * поднят: SPRING_PROFILES_ACTIVE=messaging.
 */
@Configuration(proxyBeanMethods = false)
@Profile("messaging")
class CoffeeMessagingConfig {

    @Bean
    Supplier<List<CoffeeMessage>> reportCoffees(CoffeeRepository coffees) {
        return () -> coffees.findAll().stream()
                .map(CoffeeMessage::from)
                .toList();
    }

    @Bean
    Consumer<List<CoffeeMessage>> retrieveCoffees(CoffeeWebSocketHandler handler) {
        return handler::broadcastCoffees;
    }
}
