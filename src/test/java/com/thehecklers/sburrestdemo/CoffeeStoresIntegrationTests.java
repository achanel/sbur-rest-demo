package com.thehecklers.sburrestdemo;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.neo4j.Neo4jContainer;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты хранилищ главы 6 на реальных Redis, MongoDB и Neo4j.
 *
 * По умолчанию не запускаются: нужен Docker с доступом к Docker Hub, иначе
 * образы redis:7-alpine, mongo:7 и neo4j:5 не скачаются. Запуск:
 *   STORES_INTEGRATION_TESTS=true ./mvnw test -Dtest=CoffeeStoresIntegrationTests
 */
@Testcontainers
@EnabledIfEnvironmentVariable(named = "STORES_INTEGRATION_TESTS", matches = "true")
@SpringBootTest
@AutoConfigureMockMvc
class CoffeeStoresIntegrationTests {

    @Container
    static final GenericContainer<?> redis =
            new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @Container
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @Container
    static final Neo4jContainer neo4j = new Neo4jContainer("neo4j:5").withAdminPassword("neocoffee");

    @DynamicPropertySource
    static void storeProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("spring.mongodb.uri", mongo::getReplicaSetUrl);
        registry.add("spring.neo4j.uri", neo4j::getBoltUrl);
        registry.add("spring.neo4j.authentication.username", () -> "neo4j");
        registry.add("spring.neo4j.authentication.password", () -> "neocoffee");
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void redisTemplateStoresAndListsCoffee() throws Exception {
        String id = createCoffee("/redis/template/coffees", "Template Kaffa");

        mvc.perform(get("/redis/template/coffees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(id)))
                .andExpect(jsonPath("$[*].name", hasItem("Template Kaffa")));
    }

    @Test
    void redisRepositoryStoresReadsAndDeletesCoffee() throws Exception {
        String id = createCoffee("/redis/coffees", "Repository Kaffa");

        mvc.perform(get("/redis/coffees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Repository Kaffa"));

        mvc.perform(delete("/redis/coffees/{id}", id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/redis/coffees/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void mongoStoresReadsAndDeletesCoffee() throws Exception {
        String id = createCoffee("/mongo/coffees", "Mongo Kaffa");

        mvc.perform(get("/mongo/coffees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mongo Kaffa"));

        mvc.perform(delete("/mongo/coffees/{id}", id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/mongo/coffees/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void neo4jStoresReadsAndDeletesCoffee() throws Exception {
        String id = createCoffee("/neo/coffees", "Neo4j Kaffa");

        mvc.perform(get("/neo/coffees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Neo4j Kaffa"));

        mvc.perform(delete("/neo/coffees/{id}", id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/neo/coffees/{id}", id))
                .andExpect(status().isNotFound());
    }

    private String createCoffee(String path, String name) throws Exception {
        String response = mvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }
}
