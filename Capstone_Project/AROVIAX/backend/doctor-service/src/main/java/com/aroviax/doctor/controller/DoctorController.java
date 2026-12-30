package com.aroviax.doctor.controller;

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
import com.aroviax.doctor.entity.*;
import com.aroviax.doctor.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@RestController @RequestMapping("/api/doctors")
public class DoctorController {
    record Profile(@NotBlank String name, @NotBlank String specialty, @NotNull Long departmentId, String bio, @Min(0) int fee) {}
    record Hours(@NotNull DayOfWeek day, @NotNull LocalTime startTime, @NotNull LocalTime endTime) {}
    record Name(@NotBlank String name) {}
    private final DoctorRepository doctors;
    private final DepartmentRepository departments;
    private final AvailabilityRepository hours;
    private final LeaveRepository leaves;
    private final ApiClient api;
    private final Tokens tokens;
    public DoctorController(DoctorRepository doctors, DepartmentRepository departments, AvailabilityRepository hours,
                            LeaveRepository leaves, ApiClient api, Tokens tokens) {
        this.doctors = doctors; this.departments = departments; this.hours = hours; this.leaves = leaves; this.api = api; this.tokens = tokens;
    }
    @GetMapping List<Doctor> list() { return doctors.findAll(); }
    @GetMapping("/{id}") Doctor one(@PathVariable Long id) {
        return doctors.findById(id).orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Doctor not found"));
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN') or (hasRole('DOCTOR') and #id.toString() == authentication.name)")
    Doctor save(@PathVariable Long id, @Valid @RequestBody Profile r) {
        var d = doctors.findById(id).orElseGet(Doctor::new);
        d.id = id; d.name = r.name(); d.specialty = r.specialty(); d.departmentId = r.departmentId(); d.bio = r.bio(); d.fee = r.fee();
        return doctors.save(d);
    }
    @GetMapping("/departments") List<Department> departments() { return departments.findAll(); }
    @PostMapping("/departments") @PreAuthorize("hasRole('ADMIN')")
    Department add(@Valid @RequestBody Name r) { var d = new Department(); d.name = r.name(); return departments.save(d); }

    /** Bookable half-hour start times for one date, before existing bookings are removed. */
    @GetMapping("/{id}/slots")
    List<LocalDateTime> slots(@PathVariable Long id, @RequestParam LocalDate date) {
        var out = new ArrayList<LocalDateTime>();
        if (leaves.findByDoctorId(id).stream().anyMatch(l -> l.leaveDate.equals(date))) return out;
        for (var a : hours.findByDoctorId(id)) {
            if (a.day != date.getDayOfWeek()) continue;
            var end = date.atTime(a.endTime);
            for (var t = date.atTime(a.startTime); !t.plusMinutes(30).isAfter(end); t = t.plusMinutes(30)) out.add(t);
        }
        return out;
    }
    @GetMapping("/{id}/availability") List<Availability> availability(@PathVariable Long id) { return hours.findByDoctorId(id); }

    private List<LocalDateTime> booked(Long id) {
        return Arrays.stream(api.call(HttpMethod.GET, "appointment-service", "/api/appointments/internal/booked/" + id,
            tokens.service(), String[].class)).map(LocalDateTime::parse).toList();
    }
    @PutMapping("/me/availability") @PreAuthorize("hasRole('DOCTOR')") @Transactional
    Availability set(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Hours r) {
        var id = Tokens.id(jwt);
        if (!r.endTime().isAfter(r.startTime())) throw fail(HttpStatus.BAD_REQUEST, "End time must be after start time");
        boolean clash = booked(id).stream().anyMatch(t -> t.getDayOfWeek() == r.day()
            && (t.toLocalTime().isBefore(r.startTime()) || t.toLocalTime().plusMinutes(30).isAfter(r.endTime())));
        if (clash) throw fail(HttpStatus.CONFLICT, "Existing appointments fall outside these hours");
        var a = hours.findByDoctorId(id).stream().filter(x -> x.day == r.day()).findFirst().orElseGet(Availability::new);
        a.doctorId = id; a.day = r.day(); a.startTime = r.startTime(); a.endTime = r.endTime();
        return hours.save(a);
    }
    @GetMapping("/me/leave") @PreAuthorize("hasRole('DOCTOR')")
    List<Leave> leave(@AuthenticationPrincipal Jwt jwt) { return leaves.findByDoctorId(Tokens.id(jwt)); }

    @PostMapping("/me/leave") @PreAuthorize("hasRole('DOCTOR')")
    Leave addLeave(@AuthenticationPrincipal Jwt jwt, @RequestParam LocalDate date) {
        var id = Tokens.id(jwt);
        if (booked(id).stream().anyMatch(t -> t.toLocalDate().equals(date)))
            throw fail(HttpStatus.CONFLICT, "You have appointments on this date");
        var l = new Leave(); l.doctorId = id; l.leaveDate = date;
        return leaves.save(l);
    }
}
