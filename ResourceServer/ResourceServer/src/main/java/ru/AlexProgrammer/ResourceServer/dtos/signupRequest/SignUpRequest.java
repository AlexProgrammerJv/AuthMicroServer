package ru.AlexProgrammer.ResourceServer.dtos.signupRequest;

import lombok.Data;

import java.util.Set;

@Data
public class SignUpRequest {
    private Long id;
    private String username;
    private String email;
    private Set<String> role;
}
