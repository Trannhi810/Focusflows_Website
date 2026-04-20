package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ScheduleResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String color;
    private Boolean isAllDay;
    private String recurrenceRule;
    private String status;
    private Long taskId;
    private String taskTitle;
    private Long sessionId;
    private LocalDateTime createdAt;
}
