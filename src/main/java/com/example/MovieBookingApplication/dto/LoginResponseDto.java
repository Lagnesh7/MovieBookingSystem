package com.example.MovieBookingApplication.dto;


import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class LoginResponseDto {
    private String jwtToken;
    private String username;
    Set<String> roles;
}
