package com.aroviax.medicalrecord.controller;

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
import com.aroviax.medicalrecord.entity.*;
import com.aroviax.medicalrecord.repository.RecordRepository;

@RestController @RequestMapping("/api/records")
public class RecordController {
    record Item(@NotBlank String medicine, @NotBlank String dosage, String instructions) {}
    record Consultation(@NotNull Long appointmentId, @NotBlank String notes, @NotBlank String diagnosis, List<@Valid Item> items) {}
    record Visit(Long patientId, Long doctorId, String patientName, String doctorName, String status) {}
    private final RecordRepository records;
    private final ApiClient api;
    private final Tokens tokens;
    private final Events events;
    public RecordController(RecordRepository records, ApiClient api, Tokens tokens, Events events) {
        this.records = records; this.api = api; this.tokens = tokens; this.events = events;
    }
    @PostMapping @PreAuthorize("hasRole('DOCTOR')") @Transactional @ResponseStatus(HttpStatus.CREATED)
    MedicalRecord create(@Valid @RequestBody Consultation r, @AuthenticationPrincipal Jwt jwt) {
        var path = "/api/appointments/" + r.appointmentId();
        var visit = api.call(HttpMethod.GET, "appointment-service", path, jwt.getTokenValue(), Visit.class);
        if (!visit.doctorId().equals(Tokens.id(jwt))) throw fail(HttpStatus.FORBIDDEN, "Not your patient");
        if (!"CHECKED_IN".equals(visit.status())) throw fail(HttpStatus.CONFLICT, "Check the patient in first");
        var m = new MedicalRecord();
        m.appointmentId = r.appointmentId(); m.patientId = visit.patientId(); m.doctorId = visit.doctorId();
        m.patientName = visit.patientName(); m.doctorName = visit.doctorName(); m.notes = r.notes(); m.diagnosis = r.diagnosis();
        for (var i : r.items() == null ? List.<Item>of() : r.items()) {
            var p = new PrescriptionItem(); p.medicine = i.medicine(); p.dosage = i.dosage(); p.instructions = i.instructions(); m.items.add(p);
        }
        records.saveAndFlush(m);
        if (!m.items.isEmpty()) events.publish("PrescriptionGenerated", m.patientId, "A new prescription is ready", Map.of());
        // A failure here rolls the record back.
        api.call(HttpMethod.POST, "appointment-service", path + "/complete", tokens.service(), Void.class);
        return m;
    }
    @GetMapping @PreAuthorize("hasRole('PATIENT')")
    List<MedicalRecord> mine(@AuthenticationPrincipal Jwt jwt) { return records.findByPatientIdOrderByCreatedAtDesc(Tokens.id(jwt)); }

    @GetMapping("/patient/{patientId}") @PreAuthorize("hasRole('DOCTOR')")
    List<MedicalRecord> history(@PathVariable Long patientId, @AuthenticationPrincipal Jwt jwt) {
        api.call(HttpMethod.GET, "appointment-service", "/api/appointments/assigned/" + patientId, jwt.getTokenValue(), Void.class);
        return records.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
}
