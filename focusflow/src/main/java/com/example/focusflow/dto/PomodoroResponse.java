package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PomodoroResponse {
    private Long id;
    private Integer focusMinutes;
    private Integer breakMinutes;
    private Integer actualFocusMinutes;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Long taskId;
    private String taskTitle;
    private Long userId;
}
