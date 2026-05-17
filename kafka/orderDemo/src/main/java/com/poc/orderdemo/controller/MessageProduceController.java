package com.poc.orderdemo.controller;

import com.poc.orderdemo.message.CustomMessage;
import com.poc.orderdemo.service.MessageProducer;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class MessageProduceController {
    private final MessageProducer messageProducer;

    @PostMapping("/send-message")
    public ResponseEntity<CustomMessage> sendMessage(@RequestBody CustomMessage message) {
        System.out.println("Sending message: " + message.getTitle() + " - " + message.getContent());
        messageProducer.sendMessage(message);
        return ResponseEntity.ok(message);
    }
}
