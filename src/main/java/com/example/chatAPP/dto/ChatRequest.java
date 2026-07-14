package com.example.chatAPP.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    private String userId = UUID.randomUUID().toString();
    private String message;

    // getters + setters
}
