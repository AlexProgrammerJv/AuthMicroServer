package ru.AlexProgrammer.Auth.requests.dtos.provider;

import lombok.Data;

import java.util.Set;

@Data
public class AddUserInResource {

    private Long id;
    private String username;
    private String email;
    private Set<String> role;

    public AddUserInResource(Long id, String username, String email, Set<String> role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }
}
