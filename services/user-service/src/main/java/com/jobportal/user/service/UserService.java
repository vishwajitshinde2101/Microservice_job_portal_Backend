package com.jobportal.user.service;

import com.jobportal.user.dto.request.*;
import com.jobportal.user.dto.response.UserCredentialsResponse;
import com.jobportal.user.dto.response.UserResponse;

import java.util.UUID;

public interface UserService {
    UserResponse registerUser(RegisterUserRequest request);
    UserResponse getCurrentUser(UUID userId);
    UserResponse getUserById(UUID userId);
    UserResponse updateUser(UUID userId, UpdateUserRequest request);
    void verifyEmail(VerifyEmailRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    UserCredentialsResponse getUserCredentials(String email);
}
