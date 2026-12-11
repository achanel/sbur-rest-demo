package com.thehecklers.sburrestdemo;

import org.springframework.data.repository.ListCrudRepository;

public interface CoffeeRepository extends ListCrudRepository<Coffee, String> {
}
