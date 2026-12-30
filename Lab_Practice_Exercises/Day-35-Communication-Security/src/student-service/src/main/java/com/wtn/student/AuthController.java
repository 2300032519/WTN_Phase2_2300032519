package com.wtn.student;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {
    record Login(@NotBlank String username, @NotBlank String password) {}
    record Register(@NotBlank String username, @NotBlank String password,
                    @NotBlank @Pattern(regexp = "ADMIN|FACULTY|STUDENT") String role, Long studentId) {}

    private final AppUserRepository users;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final JwtEncoder encoder;

    public AuthController(AppUserRepository users, SecretKey key) {
        this.users = users;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody Login request) {
        AppUser user = users.findByUsername(request.username())
                .filter(u -> passwords.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .claim("roles", List.of(user.getRole()));
        if (user.getStudentId() != null) {
            claims.claim("studentId", user.getStudentId());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        return Map.of("token", token, "role", user.getRole());
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody Register r) {
        if (users.findByUsername(r.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        users.save(new AppUser(r.username(), passwords.encode(r.password()), r.role(), r.studentId()));
        return Map.of("username", r.username(), "role", r.role());
    }

    // Demo accounts for local testing only
    @Bean
    CommandLineRunner seedUsers() {
        return args -> {
            seed("admin", "admin123", "ADMIN");
            seed("faculty", "faculty123", "FACULTY");
        };
    }

    private void seed(String name, String password, String role) {
        if (users.findByUsername(name).isEmpty()) {
            users.save(new AppUser(name, passwords.encode(password), role, null));
        }
    }
}
