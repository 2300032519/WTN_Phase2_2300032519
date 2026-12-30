package com.wtn.marks;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;
    private Long studentId;
    private String message;
    private Instant createdAt = Instant.now();

    protected Notification() {}

    public Notification(Long studentId, String message) {
        this.studentId = studentId;
        this.message = message;
    }

    public Long getNotificationId() { return notificationId; }
    public Long getStudentId() { return studentId; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}
