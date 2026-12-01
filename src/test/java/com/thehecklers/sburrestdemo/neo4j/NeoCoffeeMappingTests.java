package com.thehecklers.sburrestdemo.neo4j;

import org.junit.jupiter.api.Test;
import org.springframework.data.neo4j.core.mapping.Neo4jMappingContext;
import org.springframework.data.neo4j.core.mapping.Neo4jPersistentEntity;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверка маппинга без Neo4j: Neo4jMappingContext читает аннотации @Node и @Id.
 */
class NeoCoffeeMappingTests {

    @Test
    void coffeeIsMappedToCoffeeNode() {
        Neo4jMappingContext context = new Neo4jMappingContext();
        context.setInitialEntitySet(Set.of(NeoCoffee.class));

        Neo4jPersistentEntity<?> entity = context.getRequiredPersistentEntity(NeoCoffee.class);

        assertThat(entity.getPrimaryLabel()).isEqualTo("Coffee");
        assertThat(entity.getIdProperty().getName()).isEqualTo("id");
    }
}
