package com.minibank.kafka;

import com.google.gson.Gson;
import com.minibank.domain.TransactionEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

public class TransactionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventConsumer.class);
    private static final String DLQ_TOPIC = "transaction-events-dlq";

    private final KafkaConsumer<String, String> consumer;
    private final KafkaProducer<String, String> dlqProducer;
    private final Gson gson = new Gson();
    private final Set<String> processedEventIds = new HashSet<>();
    private volatile boolean running = true;

    public TransactionEventConsumer(String bootstrapServers) {
        Properties consumerProps = getProperties(bootstrapServers);
        this.consumer = new KafkaConsumer<>(consumerProps);

        Properties dlqProps = new Properties();
        dlqProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        dlqProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        dlqProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        dlqProps.put(ProducerConfig.ACKS_CONFIG, "all");
        this.dlqProducer = new KafkaProducer<>(dlqProps);

        consumer.subscribe(Collections.singletonList("transaction-events"));
    }

    public void start() {
        while (running && consumer.assignment().isEmpty()) {
            consumer.poll(Duration.ofMillis(500));
        }
        while (running) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
            for (ConsumerRecord<String, String> record : records) {
                try {
                    processRecord(record);
                    consumer.commitSync();
                } catch (Exception e) {
                    log.error("Ошибка обработки сообщения, отправка в DLQ. partition={}, offset={}, error={}",
                            record.partition(), record.offset(), e.getMessage());
                    sendToDlq(record, e);
                    consumer.commitSync();
                }
            }
        }
    }

    public void stop() {
        running = false;
    }

    private static Properties getProperties(String bootstrapServers) {
        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "transaction-consumer-" + System.currentTimeMillis());
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        return consumerProps;
    }

    private void processRecord(ConsumerRecord<String, String> record) {
        TransactionEvent event = gson.fromJson(record.value(), TransactionEvent.class);

        if (event == null || event.getEventId() == null) {
            throw new IllegalArgumentException("Некорректное событие: отсутствует eventId");
        }

        if (processedEventIds.contains(event.getEventId())) {
            log.info("Дубликат eventId={}, пропускаем", event.getEventId());
            return;
        }

        log.info("[CONSUMER] Уведомление отправлено для eventId={}", event.getEventId());
        processedEventIds.add(event.getEventId());
    }

    private void sendToDlq(ConsumerRecord<String, String> record, Exception e) {
        ProducerRecord<String, String> dlqRecord =
                new ProducerRecord<>(DLQ_TOPIC, record.key(), record.value());
        dlqProducer.send(dlqRecord, (metadata, ex) -> {
            if (ex != null) {
                log.error("Не удалось отправить в DLQ: {}", ex.getMessage());
            } else {
                log.info("Сообщение отправлено в DLQ: partition={}, offset={}",
                        metadata.partition(), metadata.offset());
            }
        });
        dlqProducer.flush();
    }
}
