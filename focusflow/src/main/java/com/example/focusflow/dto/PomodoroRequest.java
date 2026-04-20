package com.example.focusflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PomodoroRequest {
    private Integer focusMinutes;   // Thời gian dự kiến (ví dụ: 25)
    private Integer breakMinutes;   // Thời gian nghỉ (ví dụ: 5)
    private Integer actualFocusMinutes; // Thời gian thực tế tập trung
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Long taskId;            // Task đang thực hiện trong phiên này
}
