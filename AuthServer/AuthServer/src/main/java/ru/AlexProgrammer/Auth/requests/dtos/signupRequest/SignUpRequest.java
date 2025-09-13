package ru.AlexProgrammer.Auth.requests.dtos.signupRequest;

import lombok.Data;

import java.util.Set;

@Data
public class SignUpRequest {
    private String username;
    private String email;
    private String password;
    private Set<String> role;
}
