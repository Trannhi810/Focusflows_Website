package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private Long userId;
    private int taskCount; // Số task thuộc category này (hiển thị trên Badge)
}
