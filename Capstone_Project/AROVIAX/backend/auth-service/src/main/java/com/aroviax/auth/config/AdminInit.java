package com.aroviax.auth.config;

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
import com.aroviax.auth.repository.UserRepository;
import com.aroviax.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
@Component
public class AdminInit implements CommandLineRunner {
    private final UserRepository users;
    private final AuthService auth;
    private final String password;
    public AdminInit(UserRepository users, AuthService auth, @Value("${ADMIN_PASSWORD}") String password) {
        this.users = users; this.auth = auth; this.password = password;
    }
    @Override public void run(String... args) {
        if (users.findByRole("ADMIN").isEmpty()) auth.create("Administrator", "admin@aroviax.local", password, "ADMIN");
    }
}
