package com.jobportal.auth.service;

import com.jobportal.auth.dto.LoginRequest;
import com.jobportal.auth.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    LoginResponse refreshToken(String refreshToken);
    void logout(String refreshToken);
    Boolean validateToken(String token);
}
