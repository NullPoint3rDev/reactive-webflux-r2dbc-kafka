package io.github.stanislavkrasilnikov.reactive.controller;

import io.github.stanislavkrasilnikov.reactive.model.Order;
import io.github.stanislavkrasilnikov.reactive.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private OrderService orderService;

    @Test
    void create_returns201AndOrder() {
        Order input = new Order();
        input.setAmount(100);

        Order saved = new Order();
        saved.setOrderId("id-1");
        saved.setAmount(100);
        saved.setCreatedAt(Instant.now());
        saved.setUpdatedAt(Instant.now());

        when(orderService.create(any(Order.class))).thenReturn(Mono.just(saved));

        webTestClient.post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(input)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.orderId").isEqualTo("id-1")
                .jsonPath("$.amount").isEqualTo(100);

        verify(orderService).create(any(Order.class));
    }

    @Test
    void getById_returns200AndOrder() {
        Order order = new Order();
        order.setOrderId("id-1");
        order.setAmount(50);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        when(orderService.findById("id-1")).thenReturn(Mono.just(order));

        webTestClient.get()
                .uri("/api/orders/id-1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.orderId").isEqualTo("id-1")
                .jsonPath("$.amount").isEqualTo(50);

        verify(orderService).findById("id-1");
    }

    @Test
    void getById_whenNotFound_returns404() {
        when(orderService.findById("missing")).thenReturn(Mono.empty());

        webTestClient.get()
                .uri("/api/orders/missing")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void getAll_returns200AndList() {
        Order o1 = new Order();
        o1.setOrderId("id-1");
        o1.setAmount(10);
        o1.setCreatedAt(Instant.now());
        o1.setUpdatedAt(Instant.now());
        Order o2 = new Order();
        o2.setOrderId("id-2");
        o2.setAmount(20);
        o2.setCreatedAt(Instant.now());
        o2.setUpdatedAt(Instant.now());

        when(orderService.findAll()).thenReturn(Flux.just(o1, o2));

        webTestClient.get()
                .uri("/api/orders")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Order.class)
                .hasSize(2)
                .consumeWith(result -> {
                    List<Order> body = result.getResponseBody();
                    assertThat(body).isNotNull();
                    assertThat(body.get(0).getOrderId()).isEqualTo("id-1");
                    assertThat(body.get(1).getOrderId()).isEqualTo("id-2");
                });

        verify(orderService).findAll();
    }
}
