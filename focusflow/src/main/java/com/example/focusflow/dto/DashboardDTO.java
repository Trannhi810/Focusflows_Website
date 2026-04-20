package com.example.focusflow.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardDTO {
    private int totalTasksTodo;
    private int totalTasksDone;
    private long totalFocusMinutesToday;
    
    // Thống kê chuỗi ngày
    private int currentStreak;
    private int longestStreak;
    
    // Thống kê giờ học theo tuần (7 ngày gần nhất)
    private List<Long> weeklyHours;
    
    // Hệ thống cấp độ
    private int level;
    private int pointsToNextLevel;
    
    // Các chỉ số khác (giả lập dựa trên data thật)
    private int accuracy; // Tỉ lệ hoàn thành task trên tổng task
    private int points; // Tổng điểm (mỗi task xong = 100 điểm)
}
