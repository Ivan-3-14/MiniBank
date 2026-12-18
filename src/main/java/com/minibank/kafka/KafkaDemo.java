package com.minibank.kafka;

import com.minibank.domain.TransactionEvent;

public class KafkaDemo {
    public static void main(String[] args) throws Exception {
        String bootstrap = "localhost:9092";

        TransactionEventProducerError producerError = new TransactionEventProducerError(bootstrap);
        TransactionEventProducer producer = new TransactionEventProducer(bootstrap);

        TransactionEvent warmup = new TransactionEvent(
                "evt-warmup",
                "txn-0",
                "0",
                "0",
                1.0
        );
        producer.publish(warmup);
        Thread.sleep(2000);

        TransactionEventConsumerError consumerError = new TransactionEventConsumerError(bootstrap);
        Thread errorThread = new Thread(() -> {
            try {
                consumerError.start();
            } catch (Exception e) {
                System.out.println("[DEMO] ERROR-consumer упал: " + e.getClass().getSimpleName()
                        + ": " + e.getMessage()
                );
            }
        });
        errorThread.setDaemon(false);
        errorThread.start();

        TransactionEventConsumer consumer = new TransactionEventConsumer(bootstrap);
        Thread fixedThread = new Thread(() -> {
            try {
                consumer.start();
            } catch (Exception e) {
                System.out.println("[DEMO] FIXED-consumer упал: " + e.getClass().getSimpleName()
                        + ": " + e.getMessage()
                );
            }
        });
        fixedThread.setDaemon(false);
        fixedThread.start();

        Thread.sleep(5000);

        System.out.println("\n========== ДЕМО 1: ДУБЛИКАТ eventId ==========");
        TransactionEvent event = new TransactionEvent(
                "evt-001",
                "txn-100",
                "1",
                "2",
                500.0
        );
        System.out.println("--- ERROR-producer (acks=0, без callback) ---");
        producerError.publish(event);
        Thread.sleep(1500);
        System.out.println("--- FIXED-producer (acks=all, callback) ---");
        producer.publish(event);
        Thread.sleep(1500);
        System.out.println("--- Повторная отправка evt-001 ---");
        producer.publish(event);
        Thread.sleep(1500);

        System.out.println("\n========== ДЕМО 2: БИТОЕ СООБЩЕНИЕ ==========");
        producer.publishRaw("evt-broken", "NOT_A_VALID_JSON");
        Thread.sleep(2000);

        System.out.println("\n========== ДЕМО 3: ВАЛИДНОЕ СООБЩЕНИЕ ==========");
        TransactionEvent event2 = new TransactionEvent(
                "evt-002",
                "txn-101",
                "3",
                "4",
                250.0
        );
        producer.publish(event2);
        Thread.sleep(2000);

        Thread.sleep(3000);

        producer.close();
        producerError.close();
        consumer.stop();
        consumerError.stop();

        fixedThread.join(3000);
        errorThread.join(3000);
    }
}
