package io.github.stanislavkrasilnikov.reactive.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverRecord;

@Service
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final KafkaReceiver<String, String> kafkaReceiver;

    public OrderEventConsumer(KafkaReceiver<String, String> kafkaReceiver) {
        this.kafkaReceiver = kafkaReceiver;
    }

    @PostConstruct
    public void startConsuming() {
        kafkaReceiver.receive()
                .doOnNext(record -> {
                    try {
                        processRecord(record);
                        record.receiverOffset().acknowledge();
                    } catch (Exception e) {
                        log.error("Failed to process record key={}", record.key(), e);
                        record.receiverOffset().acknowledge();
                    }
                })
                .doOnError(e -> log.error("Kafka receive error", e))
                .subscribe();
    }

    private void processRecord(ReceiverRecord<String, String> record) {
        String key = record.key();
        String value = record.value();
        log.info("Order event: key={}, value={}", key, value);
        record.receiverOffset().acknowledge();
    }
}
