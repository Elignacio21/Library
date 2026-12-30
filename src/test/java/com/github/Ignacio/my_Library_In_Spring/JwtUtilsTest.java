package com.github.Ignacio.my_Library_In_Spring;

import com.github.Ignacio.my_Library_In_Spring.Security.Jwt.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class JwtUtilsTest {

    private static final String SECRET =
            "dGVzdC1zZWNyZXQtZm9yLWp3dC11bml0LXRlc3RzLTEyMzQ1Njc4OTA=";

    private final UserDetails user = User.withUsername("nacho")
            .password("x").authorities("ROLE_USER").build();

    private JwtUtils buildJwtUtils(long expirationMs) {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("app.jwt.secret", SECRET)
                .withProperty("app.jwt.expiration-ms", Long.toString(expirationMs));
        return new JwtUtils(environment);
    }

    @Test
    void tokenWith1msLifetimeFailsIsValid() throws InterruptedException {
        JwtUtils utils = buildJwtUtils(1L);
        String token = utils.generateTokenByName(user);

        Thread.sleep(20);

        assertFalse(utils.isValid(token));
    }

    @Test
    void expMinusIatEqualsConfiguredValue() {
        long expirationMs = 3_600_000L;
        JwtUtils utils = buildJwtUtils(expirationMs);
        String token = utils.generateTokenByName(user);

        Claims claims = Jwts.parser()
                .verifyWith((SecretKey) utils.key())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        long diffSeconds = (claims.getExpiration().getTime()
                - claims.getIssuedAt().getTime()) / 1000;

        assertEquals(expirationMs / 1000, diffSeconds);
    }
}