package com.example.focusflow.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * DTO nhận dữ liệu từ Frontend khi tạo hoặc cập nhật Task.
 * Chỉ chứa những gì Frontend cần gửi lên - không expose toàn bộ Entity.
 */
@Data
public class TaskRequest {
    private String title;
    private String description;
    private String status;      // BACKLOG | TODO | DOING | DONE
    private String priority;    // Low | Medium | High
    private Integer position;
    private LocalDate dueDate;
    private Long categoryId;    // Frontend chỉ gửi ID, không gửi nguyên Object
}
