package com.aroviax.common.event;

import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name = "outbox")
public class OutboxEvent {
    @Id public String id;
    @Column(length = 2000) public String payload;
    public Instant createdAt = Instant.now();
}
