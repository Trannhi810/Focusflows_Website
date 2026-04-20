package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO trả về cho Frontend - chỉ chứa những gì cần thiết để hiển thị.
 * Dùng @Builder để dễ dàng map từ Entity sang DTO trong Service.
 */
@Data
@Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Integer position;
    private LocalDate dueDate;
    private LocalDateTime completedAt;
    private Integer pomodoroCount;
    private Integer timeSpent;
    private Long categoryId;
    private String categoryName; // Tên category để hiển thị Label trên Card Kanban
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
