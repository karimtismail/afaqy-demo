package com.poc.orderdemo.service;

import com.poc.orderdemo.message.CustomMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class MessageConsumer {

    @KafkaListener(topics = "my-topic", groupId = "sample-consumer-group")
    public void listen(CustomMessage message) {
        System.out.println("Received message: " + message.getTitle() + " - " + message.getContent());
    }
}