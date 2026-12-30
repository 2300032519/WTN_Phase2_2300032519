package com.aroviax.auth.controller;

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
import com.aroviax.auth.service.AuthService;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    record Register(@NotBlank String name, @NotBlank @Email String email, @Size(min = 8, max = 72) String password) {}
    record Login(@NotBlank String email, @NotBlank String password) {}
    record Account(Long id, String name, String email, String role, boolean active) {
        static Account of(User u) { return new Account(u.id, u.name, u.email, u.role, u.active); }
    }
    private final AuthService auth;
    private final UserRepository users;
    public AuthController(AuthService auth, UserRepository users) { this.auth = auth; this.users = users; }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    Account register(@Valid @RequestBody Register r) { return Account.of(auth.create(r.name(), r.email(), r.password(), "PATIENT")); }

    @PostMapping("/login")
    Map<String, Object> login(@Valid @RequestBody Login r) { return auth.login(r.email(), r.password()); }

    @PostMapping("/doctors") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    Account doctor(@Valid @RequestBody Register r) { return Account.of(auth.create(r.name(), r.email(), r.password(), "DOCTOR")); }

    @GetMapping("/users") @PreAuthorize("hasRole('ADMIN')")
    List<Account> list() { return users.findAll().stream().map(Account::of).toList(); }

    /** Blocks new logins; tokens already issued last until they expire. */
    @PatchMapping("/users/{id}/active") @PreAuthorize("hasRole('ADMIN')")
    Account active(@PathVariable Long id, @RequestParam boolean value) {
        var user = users.findById(id).orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "No such user"));
        if ("ADMIN".equals(user.role)) throw fail(HttpStatus.BAD_REQUEST, "The admin account cannot be disabled");
        user.active = value;
        return Account.of(users.save(user));
    }
}
