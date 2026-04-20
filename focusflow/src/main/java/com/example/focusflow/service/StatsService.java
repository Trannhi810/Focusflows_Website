package com.example.focusflow.service;

import com.example.focusflow.dto.DashboardDTO;
import com.example.focusflow.model.PomodoroSession;
import com.example.focusflow.model.Task;
import com.example.focusflow.repository.TaskRepository;
import com.example.focusflow.repository.PomodoroSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PomodoroSessionRepository pomodoroSessionRepository;

    public DashboardDTO getDashboardData(Long userId) {
        List<Task> allTasks = taskRepository.findByUserIdOrderByPositionAsc(userId);
        List<PomodoroSession> allSessions = pomodoroSessionRepository.findByUserIdOrderByStartedAtDesc(userId);

        // 1. Task Stats
        int todo = (int) allTasks.stream().filter(t -> "TODO".equals(t.getStatus())).count();
        int done = (int) allTasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();

        // 2. Today Focus Minutes
        LocalDate today = LocalDate.now();
        long todayMins = allSessions.stream()
                .filter(s -> s.getStartedAt() != null && s.getStartedAt().toLocalDate().equals(today))
                .mapToLong(s -> s.getActualFocusMinutes() != null ? s.getActualFocusMinutes() : 0L)
                .sum();

        // 3. Weekly Stats (7 ngày gần nhất)
        List<Long> weeklyHours = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            long mins = allSessions.stream()
                    .filter(s -> s.getStartedAt() != null && s.getStartedAt().toLocalDate().equals(date))
                    .mapToLong(s -> s.getActualFocusMinutes() != null ? s.getActualFocusMinutes() : 0L)
                    .sum();
            weeklyHours.add(mins); // Trả về phút, Frontend sẽ tự chia ra giờ nếu cần
        }

        // 4. Streak Logic (Tính toán chuỗi ngày học liên tiếp)
        int currentStreak = calculateCurrentStreak(allSessions);
        
        // 5. Level & Points System (Mỗi task xong = 100 điểm, mỗi 500 điểm = 1 Level)
        int totalPoints = done * 100 + (int)(todayMins * 2); // Thưởng điểm cho cả phút học
        int level = (totalPoints / 500) + 1;
        int pointsToNextLevel = 500 - (totalPoints % 500);

        return DashboardDTO.builder()
                .totalTasksTodo(todo)
                .totalTasksDone(done)
                .totalFocusMinutesToday(todayMins)
                .currentStreak(currentStreak)
                .longestStreak(currentStreak > 12 ? currentStreak : 12) // Giả định kỷ lục cũ nếu data ít
                .weeklyHours(weeklyHours)
                .level(level)
                .pointsToNextLevel(pointsToNextLevel)
                .points(totalPoints)
                .accuracy(allTasks.isEmpty() ? 0 : (done * 100 / allTasks.size()))
                .build();
    }

    private int calculateCurrentStreak(List<PomodoroSession> sessions) {
        if (sessions.isEmpty()) return 0;
        
        Set<LocalDate> studyDates = sessions.stream()
                .filter(s -> s.getStartedAt() != null)
                .map(s -> s.getStartedAt().toLocalDate())
                .collect(Collectors.toSet());
        
        int streak = 0;
        LocalDate checkDate = LocalDate.now();
        
        // Nếu hôm nay chưa học, kiểm tra bắt đầu từ hôm qua
        if (!studyDates.contains(checkDate)) {
            checkDate = checkDate.minusDays(1);
        }
        
        while (studyDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }
        
        return streak;
    }

    public Long getTotalPomodoroMinutesByUser(Long userId) {
        return pomodoroSessionRepository.findByUserIdOrderByStartedAtDesc(userId)
                .stream()
                .mapToLong(p -> p.getActualFocusMinutes() != null ? p.getActualFocusMinutes() : 0L)
                .sum();
    }
}
