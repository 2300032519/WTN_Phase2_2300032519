package com.aroviax.common.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.slf4j.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.backoff.FixedBackOff;
@Component
public class Events {
    private static final String TOPIC = "aroviax.events";
    private static final Logger log = LoggerFactory.getLogger(Events.class);
    private final OutboxRepository outbox;
    private final ProcessedRepository processed;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;
    private final ObjectProvider<EventHandler> handlers;

    public Events(OutboxRepository outbox, ProcessedRepository processed, KafkaTemplate<String, String> kafka,
                  ObjectMapper json, ObjectProvider<EventHandler> handlers) {
        this.outbox = outbox; this.processed = processed; this.kafka = kafka; this.json = json; this.handlers = handlers;
    }

    /** Call inside the business transaction so the event is saved with the data. */
    public void publish(String type, Long userId, String message, Map<String, String> data) {
        var row = new OutboxEvent();
        row.id = UUID.randomUUID().toString();
        try { row.payload = json.writeValueAsString(new Event(row.id, type, userId, message, data)); }
        catch (JsonProcessingException e) { throw new IllegalStateException(e); }
        outbox.save(row);
    }

    @Scheduled(fixedDelay = 2000)
    public void relay() {
        for (var row : outbox.findTop50ByOrderByCreatedAt()) {
            try {
                kafka.send(TOPIC, row.id, row.payload).get(5, TimeUnit.SECONDS);
                outbox.delete(row);
            } catch (Exception e) {
                log.warn("Kafka unavailable, event {} stays in the outbox", row.id);
                return;
            }
        }
    }

    @Transactional
    @KafkaListener(topics = TOPIC, groupId = "${spring.application.name}")
    public void consume(String payload) throws JsonProcessingException {
        var event = json.readValue(payload, Event.class);
        if (processed.existsById(event.id())) return;
        handlers.forEach(h -> h.handle(event));
        var done = new ProcessedEvent();
        done.id = event.id();
        processed.save(done);
    }

    @Bean DefaultErrorHandler kafkaErrors(KafkaTemplate<String, String> template) {
        return new DefaultErrorHandler(new DeadLetterPublishingRecoverer(template), new FixedBackOff(2000, 3));
    }
}
