package com.minibank.config;

import com.minibank.kafka.TransactionEventProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Bean
    public TransactionEventProducer transactionEventProducer(
            @Value("${spring.kafka.bootstrap-servers:localhost:9092}") String bootstrapServers) {
        return new TransactionEventProducer(bootstrapServers);
    }
}
