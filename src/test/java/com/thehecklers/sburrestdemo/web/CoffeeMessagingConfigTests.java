package com.thehecklers.sburrestdemo.web;

import com.thehecklers.sburrestdemo.Coffee;
import com.thehecklers.sburrestdemo.CoffeeRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CoffeeMessagingConfigTests {

    private final CoffeeMessagingConfig config = new CoffeeMessagingConfig();

    @Test
    void reportCoffeesMapsRepositoryContentToMessages() {
        CoffeeRepository coffees = mock(CoffeeRepository.class);
        Coffee coffee = mock(Coffee.class);
        given(coffee.getId()).willReturn("id-1");
        given(coffee.getName()).willReturn("Kaffa");
        given(coffees.findAll()).willReturn(List.of(coffee));

        Supplier<List<CoffeeMessage>> supplier = config.reportCoffees(coffees);

        assertThat(supplier.get()).containsExactly(new CoffeeMessage("id-1", "Kaffa"));
    }

    @Test
    void messageContractRoundTripsThroughJson() {
        List<CoffeeMessage> messages = List.of(new CoffeeMessage("id-1", "Kaffa"));
        JsonMapper jsonMapper = new JsonMapper();

        String json = jsonMapper.writeValueAsString(messages);
        List<CoffeeMessage> decoded = jsonMapper.readValue(json,
                new TypeReference<List<CoffeeMessage>>() {
                });

        assertThat(decoded).isEqualTo(messages);
    }

    @Test
    void retrieveCoffeesBroadcastsReceivedMessages() {
        CoffeeWebSocketHandler handler = mock(CoffeeWebSocketHandler.class);
        List<CoffeeMessage> received = List.of(new CoffeeMessage("id-1", "Kaffa"));

        Consumer<List<CoffeeMessage>> consumer = config.retrieveCoffees(handler);
        consumer.accept(received);

        verify(handler).broadcastCoffees(received);
    }
}
