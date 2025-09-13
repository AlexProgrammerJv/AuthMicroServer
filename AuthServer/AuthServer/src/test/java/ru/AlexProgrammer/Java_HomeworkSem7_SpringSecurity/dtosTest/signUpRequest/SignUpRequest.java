package ru.AlexProgrammer.Java_HomeworkSem7_SpringSecurity.dtosTest.signUpRequest;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SignUpRequest {
    private String username;
    private String password;
}
