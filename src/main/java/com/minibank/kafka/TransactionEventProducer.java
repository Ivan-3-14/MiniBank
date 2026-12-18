package com.minibank.kafka;

import com.google.gson.Gson;
import com.minibank.domain.TransactionEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

public class TransactionEventProducer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventProducer.class);

    private final KafkaProducer<String, String> producer;
    private final Gson gson = new Gson();

    public TransactionEventProducer(String bootstrapServers) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        props.put(ProducerConfig.RETRIES_CONFIG, 3);

        this.producer = new KafkaProducer<>(props);
    }

    public void publish(TransactionEvent event) {
        String json = gson.toJson(event);
        ProducerRecord<String, String> record =
                new ProducerRecord<>("transaction-events", event.getEventId(), json);

        producer.send(record, (metadata, exception) -> {
            if (exception != null) {
                log.error("Ошибка отправки события eventId={}: {}",
                        event.getEventId(), exception.getMessage());
            } else {
                log.info("Событие отправлено: eventId={}, partition={}, offset={}",
                        event.getEventId(), metadata.partition(), metadata.offset());
            }
        });
    }

    public void publishRaw(String key, String rawValue) {
        ProducerRecord<String, String> record =
                new ProducerRecord<>("transaction-events", key, rawValue);
        producer.send(record, (metadata, exception) -> {
            if (exception != null) {
                log.error("Ошибка отправки raw-сообщения key={}: {}", key, exception.getMessage());
            } else {
                log.info("Raw-сообщение отправлено: key={}, partition={}, offset={}",
                        key, metadata.partition(), metadata.offset());
            }
        });
    }

    public void close() {
        producer.close();
    }
}
