package com.example.focusflow.service;

import com.example.focusflow.model.User;
import com.example.focusflow.repository.PomodoroSessionRepository;
import com.example.focusflow.repository.TaskRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PomodoroSessionRepository pomodoroSessionRepository;

    // Lấy danh sách toàn bộ người dùng
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Lấy thống kê chung của toàn hệ thống
    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long totalTasks = taskRepository.count();
        
        // Tổng số phút học trên toàn hệ thống (của tất cả user)
        long totalFocusMinutes = pomodoroSessionRepository.findAll()
                .stream()
                .mapToLong(p -> p.getActualFocusMinutes() != null ? p.getActualFocusMinutes() : 0L)
                .sum();

        stats.put("totalUsers", totalUsers);
        stats.put("totalTasks", totalTasks);
        stats.put("totalFocusMinutesAcrossSystem", totalFocusMinutes);

        return stats;
    }
}
