package io.github.stanislavkrasilnikov.reactive.service;

import io.github.stanislavkrasilnikov.reactive.model.Order;
import io.github.stanislavkrasilnikov.reactive.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private KafkaSender<String, String> kafkaSender;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, kafkaSender);
        ReflectionTestUtils.setField(orderService, "ordersTopic", "order-events");
    }

    @Test
    void create_setsIdAndTimestampsAndSaves() {
        Order input = new Order();
        input.setAmount(100);

        when(kafkaSender.send(any())).thenReturn(Flux.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        Order result = orderService.create(input).block();

        assertThat(result).isNotNull();
        assertThat(result.getOrderId()).isNotNull().matches("^[0-9a-f-]{36}$");
        assertThat(result.getAmount()).isEqualTo(100);
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();
        assertThat(saved.getOrderId()).isEqualTo(result.getOrderId());
        assertThat(saved.getAmount()).isEqualTo(100);
    }

    @Test
    void findById_delegatesToRepository() {
        Order order = new Order();
        order.setOrderId("id-1");
        order.setAmount(50);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        when(orderRepository.findById("id-1")).thenReturn(Mono.just(order));

        Order result = orderService.findById("id-1").block();

        assertThat(result).isNotNull();
        assertThat(result.getOrderId()).isEqualTo("id-1");
        assertThat(result.getAmount()).isEqualTo(50);
        verify(orderRepository).findById("id-1");
    }

    @Test
    void findAll_delegatesToRepository() {
        Order o1 = new Order();
        o1.setOrderId("id-1");
        o1.setAmount(10);
        o1.setCreatedAt(Instant.now());
        o1.setUpdatedAt(Instant.now());

        when(orderRepository.findAll()).thenReturn(Flux.just(o1));

        var list = orderService.findAll().collectList().block();

        assertThat(list).isNotNull().hasSize(1);
        assertThat(list.get(0).getOrderId()).isEqualTo("id-1");
        verify(orderRepository).findAll();
    }
}
