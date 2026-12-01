package com.thehecklers.sburrestdemo.redis;

import com.thehecklers.sburrestdemo.CoffeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RedisCoffeeController.class)
class RedisCoffeeControllerTests {

    @Autowired
    private MockMvc mvc;

    // @SpringBootApplication создаёт CommandLineRunner seedCoffees, которому нужен
    // репозиторий JPA: в MVC-срезе его тоже приходится подменять.
    @MockitoBean
    private CoffeeRepository coffeeRepository;

    @MockitoBean
    private RedisCoffeeRepository coffees;

    @Test
    void getCoffeesReturnsRepositoryContent() throws Exception {
        given(coffees.findAll()).willReturn(List.of(
                new RedisCoffee("id-1", "Kaffa"),
                new RedisCoffee("id-2", "Café Cereza")));

        mvc.perform(get("/redis/coffees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("id-1"))
                .andExpect(jsonPath("$[0].name").value("Kaffa"))
                .andExpect(jsonPath("$[1].name").value("Café Cereza"));
    }

    @Test
    void getCoffeeByIdReturnsFoundCoffee() throws Exception {
        given(coffees.findById("id-1")).willReturn(Optional.of(new RedisCoffee("id-1", "Kaffa")));

        mvc.perform(get("/redis/coffees/{id}", "id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"))
                .andExpect(jsonPath("$.name").value("Kaffa"));
    }

    @Test
    void getCoffeeByIdReturns404ForUnknownId() throws Exception {
        given(coffees.findById("missing")).willReturn(Optional.empty());

        mvc.perform(get("/redis/coffees/{id}", "missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postCoffeeSavesCoffeeWithGeneratedId() throws Exception {
        given(coffees.save(any(RedisCoffee.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(post("/redis/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kaffa\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Kaffa"));

        verify(coffees).save(any(RedisCoffee.class));
    }

    @Test
    void postCoffeeRejectsBlankName() throws Exception {
        mvc.perform(post("/redis/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());

        verify(coffees, never()).save(any(RedisCoffee.class));
    }

    @Test
    void deleteCoffeeRemovesExistingCoffee() throws Exception {
        RedisCoffee coffee = new RedisCoffee("id-1", "Kaffa");
        given(coffees.findById("id-1")).willReturn(Optional.of(coffee));

        mvc.perform(delete("/redis/coffees/{id}", "id-1"))
                .andExpect(status().isNoContent());

        verify(coffees).delete(coffee);
    }

    @Test
    void deleteCoffeeIsIdempotentForUnknownId() throws Exception {
        given(coffees.findById("missing")).willReturn(Optional.empty());

        mvc.perform(delete("/redis/coffees/{id}", "missing"))
                .andExpect(status().isNoContent());

        verify(coffees, never()).delete(any(RedisCoffee.class));
    }
}
