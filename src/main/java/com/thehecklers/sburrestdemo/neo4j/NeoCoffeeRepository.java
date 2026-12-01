package com.thehecklers.sburrestdemo.neo4j;

import org.springframework.data.repository.ListCrudRepository;

interface NeoCoffeeRepository extends ListCrudRepository<NeoCoffee, String> {
}
