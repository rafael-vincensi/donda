package com.rafaelvincensi.backend.token;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.rafaelvincensi.backend.exception.ExpiredTokenException;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.TokenCreationException;
import com.rafaelvincensi.backend.exception.dto.InvalidRefreshTokenException;
import com.rafaelvincensi.backend.user.User;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class TokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expirationTime;

    @Value("${jwt.refresh.expiration}")
    private Long refreshExpirationTime;

    private final RefreshTokenRepository tokenRepository;

    public TokenService(RefreshTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    public String generateToken(User user) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.create()
                    .withIssuer("opium-api")
                    .withSubject(user.getEmail())
                    .withExpiresAt(Instant.now().plusMillis(expirationTime))
                    .sign(algorithm);
        } catch (JWTCreationException ex) {
            throw new TokenCreationException("Error generating token");
        }
    }

    public String validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("opium-api")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException ex) {
            return "";
        }
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available.", e);
        }
    }

    @Transactional
    public String refreshToken(User user) {
        RefreshToken token = tokenRepository.findByUser(user)
                .orElse(new RefreshToken());

        String rawToken = UUID.randomUUID().toString();
        String hashToken = hashToken(rawToken);
        Instant now = Instant.now();

        token.setUser(user);
        token.setTokenHash(hashToken);
        token.setRevokedAt(null);
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusMillis(refreshExpirationTime));

        tokenRepository.save(token);
        return rawToken;
    }

    public RefreshToken verifyRefreshToken(String rawToken) {
        String hash = hashToken(rawToken);

        RefreshToken refreshToken = tokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Token not found!"));

        if (refreshToken.getRevokedAt() != null) {
            throw new InvalidRefreshTokenException("Token has been revoked.");
        }

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new ExpiredTokenException("Please log in again.");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {
        String hash = hashToken(rawToken);

        tokenRepository.findByTokenHash(hash).ifPresent(token -> {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(Instant.now());
                tokenRepository.save(token);
            }
        });
    }
}
