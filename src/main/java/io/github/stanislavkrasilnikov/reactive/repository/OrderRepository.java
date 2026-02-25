package io.github.stanislavkrasilnikov.reactive.repository;

import io.github.stanislavkrasilnikov.reactive.model.Order;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface OrderRepository extends ReactiveCrudRepository<Order, String> {
}
