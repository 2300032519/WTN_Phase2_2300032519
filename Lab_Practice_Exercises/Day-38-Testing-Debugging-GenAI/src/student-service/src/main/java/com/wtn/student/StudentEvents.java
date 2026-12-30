package com.wtn.student;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

// Kafka producer
@Component
public class StudentEvents {
    private static final Logger log = LoggerFactory.getLogger(StudentEvents.class);
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public StudentEvents(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    public void registered(Student student) {
        try {
            String json = mapper.writeValueAsString(Map.of(
                    "studentId", student.getStudentId(),
                    "studentName", student.getStudentName(),
                    "email", student.getEmail()));
            kafka.send("student-registered", json);
            log.info("Published student-registered: {}", json);
        } catch (Exception e) {
            log.error("Student saved, but the event was not published", e);
        }
    }
}
