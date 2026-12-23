package com.tripsync.auth.service;

import com.tripsync.auth.entity.RefreshToken;
import com.tripsync.auth.repository.RefreshTokenRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.enums.AccountStatus;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.jwt.refresh-expiration-ms}")
    private Long refreshExpirationMs;

    public record RotationResult(User user, String refreshToken) {
    }

    // Generate a cryptographically secure random token.
    private String generateRawToken() {

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    // Store SHA-256 hash, never the original token.
    private String hashToken(String token) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {

            throw new IllegalArgumentException("Unable to hash refresh token", e);
        }
    }

    // Create refresh token during login.
    @Transactional
    public String createRefreshToken(String email) {

        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is disabled");
        }

        String rawToken = generateRawToken();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setTokenHash(hashToken(rawToken));

        refreshToken.setUser(user);

        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    // Validate and rotate refresh token.
    @Transactional
    public Optional<RotationResult> rotateRefreshToken(
            String rawToken
    ) {

        String tokenHash = hashToken(rawToken);

        Optional<RefreshToken> optionalToken =
                refreshTokenRepository.findByTokenHashForUpdate(
                        tokenHash
                );

        if (optionalToken.isEmpty()) {
            return Optional.empty();
        }

        RefreshToken oldToken = optionalToken.get();

        User user = oldToken.getUser();

        // Detect reuse of an already revoked token.
        if (oldToken.isRevoked()) {

            revokeAllUserTokens(user.getId());

            return Optional.empty();
        }

        if (oldToken.isExpired()) {

            oldToken.setRevokedAt(Instant.now());

            return Optional.empty();
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {

            revokeAllUserTokens(user.getId());

            return Optional.empty();
        }

        // Generate new refresh token.
        String newRawToken = generateRawToken();

        String newTokenHash = hashToken(newRawToken);

        // Revoke old token.
        oldToken.setRevokedAt(Instant.now());

        oldToken.setReplacedByTokenHash(newTokenHash);

        // Create replacement token.
        RefreshToken newToken = new RefreshToken();

        newToken.setTokenHash(newTokenHash);

        newToken.setUser(user);

        newToken.setExpiresAt(
                Instant.now().plusMillis(refreshExpirationMs)
        );

        refreshTokenRepository.save(newToken);

        return Optional.of(
                new RotationResult(user, newRawToken)
        );
    }

    // Logout: revoke a particular refresh token.
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        Optional<RefreshToken> optionalToken =
                refreshTokenRepository.findByTokenHashForUpdate(
                        tokenHash
                );

        optionalToken.ifPresent(token -> {

            if (!token.isRevoked()) {
                token.setRevokedAt(Instant.now());
            }
        });
    }

    // Revoke every active session belonging to a user.
    @Transactional
    public void revokeAllUserTokens(Long userId) {

        List<RefreshToken> tokens =
                refreshTokenRepository
                        .findAllByUser_IdAndRevokedAtIsNull(userId);

        Instant now = Instant.now();

        tokens.forEach(token -> token.setRevokedAt(now));
    }
}
