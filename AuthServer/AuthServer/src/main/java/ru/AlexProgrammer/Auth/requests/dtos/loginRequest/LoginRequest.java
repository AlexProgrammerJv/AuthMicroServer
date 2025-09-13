package ru.AlexProgrammer.Auth.requests.dtos.loginRequest;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
