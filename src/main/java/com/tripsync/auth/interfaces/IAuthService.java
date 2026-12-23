package com.tripsync.auth.interfaces;

import com.tripsync.auth.dto.request.LoginRequest;
import com.tripsync.auth.dto.response.AuthResponse;

public interface IAuthService {

    AuthResponse login(LoginRequest loginRequest);

    AuthResponse refresh(String refreshToken);

    void logout(String refreshToken);
}
