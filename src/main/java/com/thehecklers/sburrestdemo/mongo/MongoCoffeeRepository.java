package com.thehecklers.sburrestdemo.mongo;

import org.springframework.data.repository.ListCrudRepository;

interface MongoCoffeeRepository extends ListCrudRepository<MongoCoffee, String> {
}
