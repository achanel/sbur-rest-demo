package com.thehecklers.sburrestdemo.redis;

import com.thehecklers.sburrestdemo.CoffeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RedisCoffeeTemplateController.class)
class RedisCoffeeTemplateControllerTests {

    @Autowired
    private MockMvc mvc;

    // @SpringBootApplication создаёт CommandLineRunner seedCoffees, которому нужен
    // репозиторий JPA: в MVC-срезе его тоже приходится подменять.
    @MockitoBean
    private CoffeeRepository coffeeRepository;

    @MockitoBean
    private RedisOperations<String, RedisCoffee> redis;

    @MockitoBean
    private ValueOperations<String, RedisCoffee> values;

    @BeforeEach
    void setUp() {
        given(redis.opsForValue()).willReturn(values);
    }

    @Test
    void getCoffeesReadsValuesByKeysAndSkipsMissingOnes() throws Exception {
        RedisCoffee coffee = new RedisCoffee("id-1", "Kaffa");
        given(redis.keys("template-coffee:*")).willReturn(Set.of("template-coffee:id-1", "template-coffee:stale"));
        given(values.get("template-coffee:id-1")).willReturn(coffee);
        given(values.get("template-coffee:stale")).willReturn(null);

        mvc.perform(get("/redis/template/coffees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value("id-1"))
                .andExpect(jsonPath("$[0].name").value("Kaffa"));
    }

    @Test
    void postCoffeeStoresCoffeeByItsId() throws Exception {
        mvc.perform(post("/redis/template/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kaffa\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Kaffa"));

        verify(values).set(startsWith("template-coffee:"), any(RedisCoffee.class));
    }

    @Test
    void postCoffeeRejectsBlankName() throws Exception {
        mvc.perform(post("/redis/template/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
