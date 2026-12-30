package com.aroviax.appointment;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.aroviax.appointment.entity.Appointment;
import com.aroviax.appointment.repository.AppointmentRepository;
import com.aroviax.appointment.repository.SlotRepository;
import com.aroviax.appointment.repository.HistoryRepository;
import com.aroviax.appointment.service.BookingService;
import com.aroviax.common.event.Events;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BookingServiceTest {

    @Test
    void completingCheckedInAppointmentPublishesBillingEvent() {
        var appointments = mock(AppointmentRepository.class);
        var slots = mock(SlotRepository.class);
        var history = mock(HistoryRepository.class);
        var events = mock(Events.class);

        var service = new BookingService(appointments, slots, history, events);

        var appointment = new Appointment();
        appointment.id = 99L;
        appointment.patientId = 2L;
        appointment.doctorId = 4L;
        appointment.doctorName = "Shyam";
        appointment.fee = 300;
        appointment.slotStart = LocalDateTime.now().plusDays(1);
        appointment.status = "CHECKED_IN";

        var result = service.move(appointment, "CHECKED_IN", "COMPLETED");

        assertEquals("COMPLETED", result.status);
        verify(appointments).save(appointment);
        verify(history).save(argThat(h ->
            h.appointmentId.equals(99L) && h.status.equals("COMPLETED")
        ));
        verify(events).publish(
            eq("AppointmentCompleted"),
            eq(2L),
            eq("Consultation completed"),
            eq(Map.of(
                "appointmentId", "99",
                "fee", "300",
                "doctorName", "Shyam"
            ))
        );
    }

    @Test
    void invalidStatusTransitionIsRejected() {
        var appointments = mock(AppointmentRepository.class);
        var slots = mock(SlotRepository.class);
        var history = mock(HistoryRepository.class);
        var events = mock(Events.class);

        var service = new BookingService(appointments, slots, history, events);

        var appointment = new Appointment();
        appointment.status = "BOOKED";

        assertThrows(RuntimeException.class,
            () -> service.move(appointment, "CHECKED_IN", "COMPLETED"));

        verifyNoInteractions(appointments, history, events);
    }
}
