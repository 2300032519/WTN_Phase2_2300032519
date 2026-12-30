package com.aroviax.notification.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.aroviax.notification.entity.Notification;
import com.aroviax.notification.repository.NotificationRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

class NotificationControllerTest {

    NotificationRepository repo = mock(NotificationRepository.class);
    NotificationController controller = new NotificationController(repo);

    Jwt patient = Jwt.withTokenValue("test-token")
        .header("alg", "none").subject("2").build();

    @Test
    void retrievesOnlyAuthenticatedUsersNotifications() {
        controller.mine(patient);

        verify(repo).findTop50ByUserIdOrderByCreatedAtDesc(2L);
    }

    @Test
    void marksOwnNotificationAsRead() {
        var notification = new Notification();
        notification.id = 10L;
        notification.userId = 2L;

        when(repo.findById(10L)).thenReturn(Optional.of(notification));
        when(repo.save(notification)).thenReturn(notification);

        var result = controller.read(10L, true, patient);

        assertTrue(result.read);
        verify(repo).save(notification);
    }

    @Test
    void rejectsAnotherUsersNotification() {
        var notification = new Notification();
        notification.id = 10L;
        notification.userId = 5L;

        when(repo.findById(10L)).thenReturn(Optional.of(notification));

        assertThrows(ResponseStatusException.class,
            () -> controller.read(10L, true, patient));

        verify(repo, never()).save(any());
    }
}
