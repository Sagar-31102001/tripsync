package com.tripsync.auth.service;

import com.tripsync.auth.dto.request.LoginRequest;
import com.tripsync.auth.dto.response.AuthResponse;
import com.tripsync.auth.interfaces.IAuthService;
import com.tripsync.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;

    @Override
    public AuthResponse login(LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()
                )
        );

        String token = jwtService.generateToken(authentication.getName());

        String refreshToken =
                refreshTokenService.createRefreshToken(authentication.getName());

        return new AuthResponse(
                token,
                refreshToken,
                "Bearer",
                jwtService.getExpirationSeconds());
    }

    @Override
    public AuthResponse refresh(String rawRefreshToken) {

        // 1. Validate and rotate the refresh token.
        RefreshTokenService.RotationResult result =
                refreshTokenService.rotateRefreshToken(rawRefreshToken)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired refresh token"
                                )
                        );

        // 2. Get authenticated user's email.
        String email = result.user().getEmail();

        // 3. Generate a new access token.
        String accessToken = jwtService.generateToken(email);

        // 4. Return the new access and refresh tokens.
        return new AuthResponse(
                accessToken,
                result.refreshToken(),
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }

    @Override
    public void logout(String refreshToken) {

        refreshTokenService.revokeRefreshToken(refreshToken);
    }
}
