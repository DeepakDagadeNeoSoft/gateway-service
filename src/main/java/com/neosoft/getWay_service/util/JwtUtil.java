package com.neosoft.getWay_service.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.stereotype.Component;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtil {
    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    // Load or generate RSA KeyPair securely; example uses KeyPairGenerator for demo.
    public JwtUtil() throws Exception {
        KeyPair kp = KeyUtil.generateRsaKey(); // helper below
        RSAPrivateKey priv = (RSAPrivateKey) kp.getPrivate();
        RSAPublicKey pub = (RSAPublicKey) kp.getPublic();
        algorithm = Algorithm.RSA256(pub, priv);
        verifier = JWT.require(algorithm).withIssuer("gateway-service").build();
    }

    public String createToken(Long userId, String email, String scopes, long minutesValid) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer("http://localhost:9091")
                .withSubject(String.valueOf(userId))
                .withClaim("email", email)
                .withClaim("scope", scopes) // space separated
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(minutesValid * 60)))
                .sign(algorithm);
    }

    public DecodedJWT validate(String token) {
        return verifier.verify(token);
    }
}