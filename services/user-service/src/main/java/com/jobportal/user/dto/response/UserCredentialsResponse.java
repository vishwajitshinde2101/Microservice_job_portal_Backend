package com.jobportal.user.dto.response;

import com.jobportal.common.enums.AccountStatus;
import com.jobportal.common.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCredentialsResponse {
    private UUID userId;
    private String email;
    private String passwordHash;
    private Role role;
    private AccountStatus accountStatus;
    private Boolean emailVerified;
}
