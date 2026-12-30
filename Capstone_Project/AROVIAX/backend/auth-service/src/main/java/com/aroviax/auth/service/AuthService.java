package com.aroviax.auth.service;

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
import com.aroviax.auth.entity.User;
import com.aroviax.auth.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Service
public class AuthService {
    private final UserRepository users;
    private final Tokens tokens;
    private final Events events;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
    public AuthService(UserRepository users, Tokens tokens, Events events) { this.users = users; this.tokens = tokens; this.events = events; }

    @Transactional
    public User create(String name, String email, String password, String role) {
        var clean = email.trim().toLowerCase();
        if (users.findByEmail(clean).isPresent()) throw fail(HttpStatus.CONFLICT, "Email is already registered");
        var user = new User();
        user.name = name; user.email = clean; user.role = role; user.password = bcrypt.encode(password);
        users.save(user);
        events.publish("UserRegistered", user.id, "Welcome to AROVIAX", Map.of("role", role, "name", name, "email", clean));
        return user;
    }
    public Map<String, Object> login(String email, String password) {
        var user = users.findByEmail(email.trim().toLowerCase())
            .filter(u -> u.active && bcrypt.matches(password, u.password))
            .orElseThrow(() -> fail(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return Map.of("token", tokens.issue(String.valueOf(user.id), user.role, user.name, user.email),
            "id", user.id, "role", user.role, "name", user.name);
    }
}
