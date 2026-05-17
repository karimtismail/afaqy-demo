package com.poc;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;
import java.util.UUID;

public class ProducerDemo {
    private static final Logger log = LoggerFactory.getLogger(ProducerDemo.class);

    public static void main(String[] args) {
        log.info("I am a Kafka Producer");

        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "127.0.0.1:9092");
        properties.put(ProducerConfig.CLIENT_ID_CONFIG, UUID.randomUUID().toString());
        properties.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ProducerConfig.ACKS_CONFIG, "all");

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(properties)) {
            for (int i = 0; i < 10; i++) {
                String key = "id_" + i;
                String value = "htest " + i;

                ProducerRecord<String, String> record =
                        new ProducerRecord<>("demoJavaTopic", key, value);

                producer.send(record, (metadata, e) -> {
                    if (e == null) {
                        log.info("Sent → topic: {}, key: {}, partition: {}, offset: {}, ts: {}",
                                metadata.topic(), key,
                                metadata.partition(), metadata.offset(),
                                metadata.timestamp());
                    } else {
                        log.error("Error sending key: {}", key, e);
                    }
                });
            }
            producer.flush();
        } catch (Exception e) {
            log.error("Producer error", e);
        }

        log.info("Producer done");
    }
}