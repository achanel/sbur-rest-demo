package com.thehecklers.sburrestdemo.redis;

import org.springframework.data.repository.ListCrudRepository;

interface RedisCoffeeRepository extends ListCrudRepository<RedisCoffee, String> {
}
