package ru.AlexProgrammer.Auth.requests.dtos.messageResponse;

import lombok.Data;

@Data
public class MessageResponse {
    private String message;

    public MessageResponse(String message) {
        this.message = message;
    }
}
