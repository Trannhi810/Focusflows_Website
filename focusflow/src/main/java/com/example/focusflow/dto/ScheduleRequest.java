package com.example.focusflow.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScheduleRequest {
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String color;
    private Boolean isAllDay;
    private String recurrenceRule; // FREQ=DAILY | FREQ=WEEKLY;BYDAY=MO,WE,FR
    private String status;
    private Long taskId;
    private Long sessionId;
}
