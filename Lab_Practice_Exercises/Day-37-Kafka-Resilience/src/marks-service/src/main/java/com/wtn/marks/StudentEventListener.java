package com.wtn.marks;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

// Kafka consumer
@Component
public class StudentEventListener {
    private static final Logger log = LoggerFactory.getLogger(StudentEventListener.class);
    private final NotificationRepository notifications;
    private final ObjectMapper mapper;

    public StudentEventListener(NotificationRepository notifications, ObjectMapper mapper) {
        this.notifications = notifications;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "student-registered")
    public void onRegistered(String json) throws JsonProcessingException {
        JsonNode event = mapper.readTree(json);
        String message = "Welcome " + event.get("studentName").asText() + ", your registration is complete.";
        notifications.save(new Notification(event.get("studentId").asLong(), message));
        log.info("Notification saved: {}", message);
    }
}
