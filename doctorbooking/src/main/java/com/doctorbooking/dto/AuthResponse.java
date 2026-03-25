package com.doctorbooking.dto;

import com.doctorbooking.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private Integer userId;
    private String email;
    private String fullName;
    private UserRole role;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}