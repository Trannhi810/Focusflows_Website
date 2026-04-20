package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class FlashcardResponse {
    private Long id;
    private String question;
    private String answer;
    private LocalDate nextReviewDate;
    private Integer reviewCount;
    private Double easeFactor;
    private Integer interval;
    private Long sessionId;
    private LocalDateTime createdAt;
    // Cho biết hôm nay có cần ôn thẻ này không (dùng để filter trên UI)
    private boolean dueToday;
}
