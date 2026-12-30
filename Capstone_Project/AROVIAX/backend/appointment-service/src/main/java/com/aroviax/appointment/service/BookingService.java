package com.aroviax.appointment.service;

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
import com.aroviax.appointment.entity.*;
import com.aroviax.appointment.repository.*;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class BookingService {
    private final AppointmentRepository appointments;
    private final SlotRepository slots;
    private final HistoryRepository history;
    private final Events events;
    public BookingService(AppointmentRepository appointments, SlotRepository slots, HistoryRepository history, Events events) {
        this.appointments = appointments; this.slots = slots; this.history = history; this.events = events;
    }
    /** The unique key on slot_reservations settles concurrent requests; the loser rolls back. */
    @Transactional
    public Appointment book(Appointment a) {
        if (!a.slotStart.isAfter(LocalDateTime.now())) throw fail(HttpStatus.BAD_REQUEST, "Choose a future slot");
        appointments.save(a);
        var s = new SlotReservation();
        s.doctorId = a.doctorId; s.slotStart = a.slotStart; s.appointmentId = a.id;
        try { slots.saveAndFlush(s); }
        catch (DataIntegrityViolationException e) { throw fail(HttpStatus.CONFLICT, "That slot is already booked"); }
        record(a, "AppointmentBooked", "Appointment confirmed for " + a.slotStart);
        events.publish("AppointmentBooked", a.doctorId, "New appointment on " + a.slotStart, Map.of());
        return a;
    }
    @Transactional
    public Appointment move(Appointment a, String from, String to) {
        if (!a.status.equals(from)) throw fail(HttpStatus.CONFLICT, "Appointment is " + a.status);
        a.status = to;
        appointments.save(a);
        if (to.equals("CANCELLED")) {
            slots.deleteByAppointmentId(a.id);
            record(a, "AppointmentCancelled", "Appointment on " + a.slotStart + " was cancelled");
            events.publish("AppointmentCancelled", a.doctorId, "Appointment on " + a.slotStart + " was cancelled", Map.of());
        } else if (to.equals("COMPLETED")) {
            record(a, "AppointmentCompleted", "Consultation completed");
        } else {
            record(a, "AppointmentCheckedIn", "You have been checked in");
        }
        return a;
    }
    private void record(Appointment a, String type, String message) {
        var h = new History(); h.appointmentId = a.id; h.status = a.status; history.save(h);
        events.publish(type, a.patientId, message, Map.of("appointmentId", String.valueOf(a.id),
            "fee", String.valueOf(a.fee), "doctorName", a.doctorName));
    }
}
