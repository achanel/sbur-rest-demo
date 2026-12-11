package com.thehecklers.sburrestdemo.web;

import com.thehecklers.sburrestdemo.Coffee;
import com.thehecklers.sburrestdemo.CoffeeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * MVC-срез главы 7: контроллер отдаёт имя Thymeleaf-шаблона и модель,
 * а не JSON, как REST-контроллер /coffees.
 */
@WebMvcTest(CoffeePageController.class)
class CoffeePageControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CoffeeRepository coffees;

    @Test
    void pageRendersRepositoryCoffees() throws Exception {
        Coffee coffee = coffee("id-1", "Café Cereza");
        given(coffees.findAll()).willReturn(List.of(coffee));

        mvc.perform(get("/coffeepage"))
                .andExpect(status().isOk())
                .andExpect(view().name("coffees"))
                .andExpect(model().attribute("coffees", hasSize(1)))
                .andExpect(content().string(containsString("id-1")))
                .andExpect(content().string(containsString("Café Cereza")));
    }

    @Test
    void pageRefreshesItselfEveryFiveSeconds() throws Exception {
        given(coffees.findAll()).willReturn(List.of());

        mvc.perform(get("/coffeepage"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("setTimeout")))
                .andExpect(content().string(containsString("5000")));
    }

    @Test
    void emptyRepositoryRendersEmptyState() throws Exception {
        given(coffees.findAll()).willReturn(List.of());

        mvc.perform(get("/coffeepage"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Пока ни одного сорта нет")))
                .andExpect(content().string(not(containsString("<table"))));
    }

    private Coffee coffee(String id, String name) {
        Coffee coffee = mock(Coffee.class);
        given(coffee.getId()).willReturn(id);
        given(coffee.getName()).willReturn(name);
        return coffee;
    }
}
