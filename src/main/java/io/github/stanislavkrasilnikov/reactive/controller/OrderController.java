package io.github.stanislavkrasilnikov.reactive.controller;

import io.github.stanislavkrasilnikov.reactive.model.Order;
import io.github.stanislavkrasilnikov.reactive.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Order> create(@RequestBody Order order) {
        return orderService.create(order);
    }

    @GetMapping("/{orderId}")
    public Mono<Order> getById(@PathVariable String orderId) {
        return orderService.findById(orderId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @GetMapping
    public Flux<Order> getAll() {
        return orderService.findAll();
    }
}
