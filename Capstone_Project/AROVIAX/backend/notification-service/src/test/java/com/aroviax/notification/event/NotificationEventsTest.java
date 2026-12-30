package com.aroviax.notification.event;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.aroviax.common.event.Event;
import com.aroviax.notification.entity.Notification;
import com.aroviax.notification.repository.NotificationRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class NotificationEventsTest {

    NotificationRepository repo = mock(NotificationRepository.class);
    NotificationEvents handler = new NotificationEvents(repo);

    @Test
    void incomingEventCreatesNotification() {
        var event = new Event(
            "event-1", "AppointmentBooked", 2L,
            "Your appointment is confirmed", Map.of()
        );

        handler.handle(event);

        var captor = ArgumentCaptor.forClass(Notification.class);
        verify(repo).save(captor.capture());

        var notification = captor.getValue();
        assertEquals(2L, notification.userId);
        assertEquals("AppointmentBooked", notification.type);
        assertEquals("Your appointment is confirmed", notification.message);
        assertFalse(notification.read);
    }
}
