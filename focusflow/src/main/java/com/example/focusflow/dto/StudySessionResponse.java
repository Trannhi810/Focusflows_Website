package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class StudySessionResponse {
    private Long id;
    private String title;
    private String methods;
    private LocalDateTime createdAt;
    private int blurtingCount;
    private int feynmanCount;
    private int threeTwoOneCount;
    private int flashcardCount;
}
