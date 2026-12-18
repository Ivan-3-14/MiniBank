package com.minibank.kafka;

import com.google.gson.Gson;
import com.minibank.domain.TransactionEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class TransactionEventConsumerError {

    private final KafkaConsumer<String, String> consumer;
    private final Gson gson = new Gson();
    private volatile boolean running = true;

    public TransactionEventConsumerError(String bootstrapServers) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "transaction-consumer-error-" + System.currentTimeMillis());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        this.consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList("transaction-events"));
    }

    public void start() {
        while (running && consumer.assignment().isEmpty()) {
            consumer.poll(Duration.ofMillis(500));
        }
        while (running) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
            for (ConsumerRecord<String, String> record : records) {
                TransactionEvent event = gson.fromJson(record.value(), TransactionEvent.class);
                System.out.println("[ERROR-VERSION] Уведомление отправлено для eventId="
                        + event.getEventId() + ", partition=" + record.partition()
                        + ", offset=" + record.offset());
            }
        }
    }

    public void stop() {
        running = false;
    }
}
