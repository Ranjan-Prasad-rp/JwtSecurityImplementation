package com.example.jwtpractice.Controller;


import lombok.*;

@Data
@RequiredArgsConstructor
@AllArgsConstructor

@Builder
public class LoginRequest {

    private String email;
    private String password;
}
