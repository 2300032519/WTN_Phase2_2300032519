package com.aroviax.doctor.event;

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

@Component
public class DoctorEvents implements EventHandler {
    private final DoctorRepository doctors;
    public DoctorEvents(DoctorRepository doctors) { this.doctors = doctors; }
    @Override public void handle(Event e) {
        if (!"UserRegistered".equals(e.type()) || !"DOCTOR".equals(e.data().get("role")) || doctors.existsById(e.userId())) return;
        var d = new Doctor(); d.id = e.userId(); d.name = e.data().get("name"); doctors.save(d);
    }
}
