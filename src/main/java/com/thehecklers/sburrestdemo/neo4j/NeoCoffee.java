package com.thehecklers.sburrestdemo.neo4j;

import org.springframework.data.annotation.Id;
import org.springframework.data.neo4j.core.schema.Node;

import java.util.UUID;

/**
 * Кофе в Neo4j (глава 6): @Node создаёт узел с меткой "Coffee", @Id — бизнес-ключ.
 * В книге у сущности был ещё @GeneratedValue Long neoId для внутреннего id узла;
 * здесь достаточно собственного идентификатора, как у остальных хранилищ.
 */
@Node("Coffee")
public class NeoCoffee {

    @Id
    private String id;
    private String name;

    protected NeoCoffee() {
        // for Neo4j
    }

    NeoCoffee(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    NeoCoffee(String id, String name) {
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
