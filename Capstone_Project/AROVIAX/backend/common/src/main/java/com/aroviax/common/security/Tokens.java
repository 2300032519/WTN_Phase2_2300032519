package com.aroviax.common.security;

import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;
@Component
public class Tokens {
    private final JwtEncoder encoder;
    public Tokens(JwtEncoder encoder) { this.encoder = encoder; }

    public String issue(String subject, String role, String name, String email) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(subject).issuedAt(now).expiresAt(now.plusSeconds(8 * 3600))
            .claim("role", role).claim("name", name).claim("email", email).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
    public String service() { return issue("0", "SERVICE", "service", ""); }

    public static Long id(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }
    public static boolean is(Jwt jwt, String role) { return role.equals(jwt.getClaimAsString("role")); }
}
