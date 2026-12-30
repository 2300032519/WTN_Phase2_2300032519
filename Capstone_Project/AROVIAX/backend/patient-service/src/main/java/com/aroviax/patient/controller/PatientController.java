package com.aroviax.patient.controller;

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
import com.aroviax.patient.entity.Patient;
import com.aroviax.patient.repository.PatientRepository;
@RestController @RequestMapping("/api/patients")
public class PatientController {
    record Profile(@NotBlank String name, String phone, @Past LocalDate dateOfBirth, String gender, String bloodGroup,
                   String address, String emergencyName, String emergencyPhone) {}
    private final PatientRepository patients;
    private final ApiClient api;
    public PatientController(PatientRepository patients, ApiClient api) { this.patients = patients; this.api = api; }

    /** Creates the profile if the registration event has not arrived yet. */
    private Patient own(Jwt jwt) {
        return patients.findById(Tokens.id(jwt)).orElseGet(() -> {
            var p = new Patient();
            p.id = Tokens.id(jwt); p.name = jwt.getClaimAsString("name"); p.email = jwt.getClaimAsString("email");
            return patients.save(p);
        });
    }
    @GetMapping("/me") @PreAuthorize("hasRole('PATIENT')")
    Patient me(@AuthenticationPrincipal Jwt jwt) { return own(jwt); }

    @PutMapping("/me") @PreAuthorize("hasRole('PATIENT')")
    Patient update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Profile r) {
        var p = own(jwt);
        p.name = r.name(); p.phone = r.phone(); p.dateOfBirth = r.dateOfBirth(); p.gender = r.gender();
        p.bloodGroup = r.bloodGroup(); p.address = r.address(); p.emergencyName = r.emergencyName(); p.emergencyPhone = r.emergencyPhone();
        return patients.save(p);
    }
    @GetMapping @PreAuthorize("hasRole('ADMIN')")
    List<Patient> list() { return patients.findAll(); }

    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    Patient one(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        if (Tokens.is(jwt, "DOCTOR"))
            api.call(HttpMethod.GET, "appointment-service", "/api/appointments/assigned/" + id, jwt.getTokenValue(), Void.class);
        return patients.findById(id).orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "No profile yet"));
    }
}
