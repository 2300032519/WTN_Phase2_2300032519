package com.aroviax.doctor.config;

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

@Configuration
public class Seed {
    @Bean CommandLineRunner departments(DepartmentRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            for (var name : List.of("General Medicine", "Cardiology", "Orthopedics", "Pediatrics", "Dermatology")) {
                var d = new Department(); d.name = name; repo.save(d);
            }
        };
    }
}
