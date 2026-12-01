package com.thehecklers.sburrestdemo.mongo;

import org.junit.jupiter.api.Test;
import org.springframework.data.mapping.PersistentProperty;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверка маппинга без MongoDB: MongoMappingContext читает аннотации @Document и @Id.
 */
class MongoCoffeeMappingTests {

    private final MongoMappingContext context = new MongoMappingContext();

    @Test
    void coffeeIsMappedToCoffeesCollection() {
        MongoPersistentEntity<?> entity = context.getRequiredPersistentEntity(MongoCoffee.class);

        assertThat(entity.getCollection()).isEqualTo("coffees");
    }

    @Test
    void idPropertyIsStringIdField() {
        MongoPersistentEntity<?> entity = context.getRequiredPersistentEntity(MongoCoffee.class);
        PersistentProperty<?> id = entity.getIdProperty();

        assertThat(id).isNotNull();
        assertThat(id.getName()).isEqualTo("id");
        assertThat(id.getType()).isEqualTo(String.class);
    }
}
