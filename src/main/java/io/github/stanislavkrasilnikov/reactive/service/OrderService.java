package io.github.stanislavkrasilnikov.reactive.service;

import io.github.stanislavkrasilnikov.reactive.model.Order;
import io.github.stanislavkrasilnikov.reactive.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

import java.time.Instant;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaSender<String, String> kafkaSender;
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);


    @Value("${app.kafka.topic.orders:order-events")
    private String ordersTopic;

    public OrderService(OrderRepository orderRepository, KafkaSender<String, String> kafkaSender) {
        this.orderRepository = orderRepository;
        this.kafkaSender = kafkaSender;
    }

    public Mono<Order> create(Order order) {
        Instant now = Instant.now();
        order.setOrderId(UUID.randomUUID().toString());
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        order.setNewEntity(true);  // so R2DBC does INSERT, not UPDATE
        return orderRepository.save(order)
                .doOnSuccess(this::sendOrderCreatedEvent);
    }

    public Mono<Order> findById(String orderId) {
        return orderRepository.findById(orderId);
    }

    public Flux<Order> findAll() {
        return orderRepository.findAll();
    }

    private void sendOrderCreatedEvent(Order order) {
        if(order == null) return;
        String payload = "{\"orderId\":\"" + order.getOrderId()
                + "\",\"amount\":" + order.getAmount()
                + ",\"createdAt\":\"" + order.getCreatedAt() + "\"}";

        SenderRecord<String, String, String> record = SenderRecord.create(
                ordersTopic,
                null,
                System.currentTimeMillis(),
                order.getOrderId(),
                payload,
                order.getOrderId()
        );
        kafkaSender.send(Mono.just(record))
                .doOnError(e -> log.error("Kafka send failed", e))
                .subscribe();
    }
}
