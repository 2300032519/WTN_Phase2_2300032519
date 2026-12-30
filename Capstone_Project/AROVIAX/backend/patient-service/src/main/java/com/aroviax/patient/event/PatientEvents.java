package com.aroviax.patient.event;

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
@Component
public class PatientEvents implements EventHandler {
    private final PatientRepository patients;
    public PatientEvents(PatientRepository patients) { this.patients = patients; }
    @Override public void handle(Event e) {
        if (!"UserRegistered".equals(e.type()) || !"PATIENT".equals(e.data().get("role")) || patients.existsById(e.userId())) return;
        var p = new Patient();
        p.id = e.userId(); p.name = e.data().get("name"); p.email = e.data().get("email");
        patients.save(p);
    }
}
