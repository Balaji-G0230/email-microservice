package com.example.demo.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumer {

    private final JavaMailSender mailSender;
    private final ObjectMapper mapper = new ObjectMapper();

    public EmailConsumer(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @KafkaListener(topics = "${app.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String payload) {
        System.out.println("[EmailConsumer] received: " + payload);

        String to = "balaji.g0230@outlook.com";
        String subject = "Submission received";
        String body = payload;

        try {
            JsonNode json = mapper.readTree(payload);
            if (json.hasNonNull("email"))   to = json.get("email").asText();
            if (json.hasNonNull("subject")) subject = json.get("subject").asText();
            if (json.hasNonNull("message")) body = json.get("message").asText();
        } catch (Exception ignore) {
            // not JSON? send raw string
        }

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom("no-reply@example.com");
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText("Thanks! We received your message:\n\n" + body);

        mailSender.send(msg);
        System.out.println("[EmailConsumer] sent mail to " + to);
    }
}
