package com.thehecklers.sburrestdemo.mongo;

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

@WebMvcTest(MongoCoffeeController.class)
class MongoCoffeeControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private MongoCoffeeRepository coffees;

    @Test
    void getCoffeesReturnsRepositoryContent() throws Exception {
        given(coffees.findAll()).willReturn(List.of(
                new MongoCoffee("id-1", "Kaffa"),
                new MongoCoffee("id-2", "Café Cereza")));

        mvc.perform(get("/mongo/coffees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("id-1"))
                .andExpect(jsonPath("$[1].name").value("Café Cereza"));
    }

    @Test
    void getCoffeeByIdReturnsFoundCoffee() throws Exception {
        given(coffees.findById("id-1")).willReturn(Optional.of(new MongoCoffee("id-1", "Kaffa")));

        mvc.perform(get("/mongo/coffees/{id}", "id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("id-1"))
                .andExpect(jsonPath("$.name").value("Kaffa"));
    }

    @Test
    void getCoffeeByIdReturnsNotFoundForUnknownId() throws Exception {
        given(coffees.findById("missing")).willReturn(Optional.empty());

        mvc.perform(get("/mongo/coffees/{id}", "missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postCoffeeSavesCoffeeWithGeneratedId() throws Exception {
        given(coffees.save(any(MongoCoffee.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(post("/mongo/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kaffa\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Kaffa"));

        verify(coffees).save(any(MongoCoffee.class));
    }

    @Test
    void postCoffeeRejectsBlankName() throws Exception {
        mvc.perform(post("/mongo/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(coffees, never()).save(any(MongoCoffee.class));
    }

    @Test
    void deleteCoffeeRemovesExistingCoffee() throws Exception {
        MongoCoffee coffee = new MongoCoffee("id-1", "Kaffa");
        given(coffees.findById("id-1")).willReturn(Optional.of(coffee));

        mvc.perform(delete("/mongo/coffees/{id}", "id-1"))
                .andExpect(status().isNoContent());

        verify(coffees).delete(coffee);
    }
}
