package com.aroviax.appointment.controller;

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
import com.aroviax.appointment.service.BookingService;

@RestController @RequestMapping("/api/appointments")
public class AppointmentController {
    record Book(@NotNull Long doctorId, @NotNull LocalDateTime slotStart, @Size(max = 250) String reason) {}
    record DoctorInfo(String name, int fee) {}
    private final AppointmentRepository appointments;
    private final SlotRepository slots;
    private final BookingService booking;
    private final ApiClient api;
    public AppointmentController(AppointmentRepository appointments, SlotRepository slots, BookingService booking, ApiClient api) {
        this.appointments = appointments; this.slots = slots; this.booking = booking; this.api = api;
    }
    private List<String> offered(Long doctorId, LocalDate date, Jwt jwt) {
        return Arrays.asList(api.call(HttpMethod.GET, "doctor-service", "/api/doctors/" + doctorId + "/slots?date=" + date,
            jwt.getTokenValue(), String[].class));
    }
    @GetMapping("/slots")
    List<LocalDateTime> free(@RequestParam Long doctorId, @RequestParam LocalDate date, @AuthenticationPrincipal Jwt jwt) {
        var taken = slots.findByDoctorId(doctorId).stream().map(s -> s.slotStart).toList();
        return offered(doctorId, date, jwt).stream().map(LocalDateTime::parse)
            .filter(t -> t.isAfter(LocalDateTime.now()) && !taken.contains(t)).toList();
    }
    @PostMapping @PreAuthorize("hasRole('PATIENT')") @ResponseStatus(HttpStatus.CREATED)
    Appointment book(@Valid @RequestBody Book r, @AuthenticationPrincipal Jwt jwt) {
        if (offered(r.doctorId(), r.slotStart().toLocalDate(), jwt).stream().map(LocalDateTime::parse).noneMatch(r.slotStart()::equals))
            throw fail(HttpStatus.BAD_REQUEST, "The doctor is not available at that time");
        var doctor = api.call(HttpMethod.GET, "doctor-service", "/api/doctors/" + r.doctorId(), jwt.getTokenValue(), DoctorInfo.class);
        var a = new Appointment();
        a.patientId = Tokens.id(jwt); a.patientName = jwt.getClaimAsString("name");
        a.doctorId = r.doctorId(); a.doctorName = doctor.name(); a.fee = doctor.fee();
        a.slotStart = r.slotStart(); a.reason = r.reason();
        return booking.book(a);
    }
    @GetMapping
    List<Appointment> mine(@AuthenticationPrincipal Jwt jwt) {
        if (Tokens.is(jwt, "ADMIN")) return appointments.findAll();
        return Tokens.is(jwt, "DOCTOR") ? appointments.findByDoctorIdOrderBySlotStartDesc(Tokens.id(jwt))
            : appointments.findByPatientIdOrderBySlotStartDesc(Tokens.id(jwt));
    }
    @GetMapping("/{id}")
    Appointment one(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        var a = appointments.findById(id).orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Appointment not found"));
        var me = Tokens.id(jwt);
        if (!(Tokens.is(jwt, "ADMIN") || Tokens.is(jwt, "SERVICE") || a.patientId.equals(me) || a.doctorId.equals(me)))
            throw fail(HttpStatus.FORBIDDEN, "Not your appointment");
        return a;
    }
    @PatchMapping("/{id}/cancel") @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    Appointment cancel(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        var a = one(id, jwt);
        if (!a.slotStart.isAfter(LocalDateTime.now())) throw fail(HttpStatus.CONFLICT, "Past appointments cannot be cancelled");
        return booking.move(a, "BOOKED", "CANCELLED");
    }
    @PatchMapping("/{id}/check-in") @PreAuthorize("hasRole('DOCTOR')")
    Appointment checkIn(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return booking.move(one(id, jwt), "BOOKED", "CHECKED_IN"); }

    @PostMapping("/{id}/complete") @PreAuthorize("hasRole('SERVICE')")
    Appointment complete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return booking.move(one(id, jwt), "CHECKED_IN", "COMPLETED"); }

    @GetMapping("/assigned/{patientId}") @PreAuthorize("hasRole('DOCTOR')")
    void assigned(@PathVariable Long patientId, @AuthenticationPrincipal Jwt jwt) {
        if (!appointments.existsByDoctorIdAndPatientIdAndStatusNot(Tokens.id(jwt), patientId, "CANCELLED"))
            throw fail(HttpStatus.FORBIDDEN, "This patient is not assigned to you");
    }
    @GetMapping("/internal/booked/{doctorId}") @PreAuthorize("hasRole('SERVICE')")
    List<String> booked(@PathVariable Long doctorId) {
        return slots.findByDoctorId(doctorId).stream().map(s -> s.slotStart)
            .filter(t -> t.isAfter(LocalDateTime.now())).map(LocalDateTime::toString).toList();
    }
}
