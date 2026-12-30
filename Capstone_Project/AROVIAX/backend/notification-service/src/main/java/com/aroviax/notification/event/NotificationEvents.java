package com.aroviax.notification.event;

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

@Component
public class NotificationEvents implements EventHandler {
    private final NotificationRepository repo;
    public NotificationEvents(NotificationRepository repo) { this.repo = repo; }
    @Override public void handle(Event e) {
        var n = new Notification(); n.userId = e.userId(); n.type = e.type(); n.message = e.message(); repo.save(n);
    }
}
