package com.aroviax.notification.controller;

import com.aroviax.common.event.*;
import com.aroviax.common.security.Tokens;
import com.aroviax.common.web.*;
import static com.aroviax.common.web.Errors.fail;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.aroviax.notification.entity.Notification;
import com.aroviax.notification.repository.NotificationRepository;

@RestController @RequestMapping("/api/notifications")
public class NotificationController {
    record Activity(String type, Instant createdAt) {}
    private final NotificationRepository repo;
    public NotificationController(NotificationRepository repo) { this.repo = repo; }

    @GetMapping List<Notification> mine(@AuthenticationPrincipal Jwt jwt) { return repo.findTop50ByUserIdOrderByCreatedAtDesc(Tokens.id(jwt)); }

    @PatchMapping("/{id}/read")
    Notification read(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean value, @AuthenticationPrincipal Jwt jwt) {
        var n = repo.findById(id).filter(x -> x.userId.equals(Tokens.id(jwt)))
            .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Notification not found"));
        n.read = value;
        return repo.save(n);
    }
    @GetMapping("/activity") @PreAuthorize("hasRole('ADMIN')")
    List<Activity> activity() { return repo.findTop100ByOrderByCreatedAtDesc().stream().map(n -> new Activity(n.type, n.createdAt)).toList(); }
}
