package com.thehecklers.sburrestdemo.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

/**
 * Кофе в MongoDB (глава 6): @Document связывает класс с коллекцией "coffees",
 * @Id — идентификатор документа.
 */
@Document("coffees")
public class MongoCoffee {

    @Id
    private String id;
    private String name;

    protected MongoCoffee() {
        // for MongoDB
    }

    MongoCoffee(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    MongoCoffee(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
