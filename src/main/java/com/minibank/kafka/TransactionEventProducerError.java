package com.minibank.kafka;

import com.google.gson.Gson;
import com.minibank.domain.TransactionEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

public class TransactionEventProducerError {

    private final KafkaProducer<String, String> producer;
    private final Gson gson = new Gson();

    public TransactionEventProducerError(String bootstrapServers) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        //acks=0
        props.put(ProducerConfig.ACKS_CONFIG, "0");
        this.producer = new KafkaProducer<>(props);
    }

    public void publish(TransactionEvent event) {
        String json = gson.toJson(event);
        ProducerRecord<String, String> record =
                new ProducerRecord<>("transaction-events", event.getEventId(), json);

        // без callback
        producer.send(record);
    }

    public void close() {
        producer.close();
    }
}
