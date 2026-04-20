package com.example.focusflow.dto;

import lombok.Data;

@Data
public class FlashcardRequest {
    private String question;
    private String answer;
    private Long sessionId;
}
