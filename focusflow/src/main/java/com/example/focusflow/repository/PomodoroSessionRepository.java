package com.example.focusflow.repository;

import com.example.focusflow.model.PomodoroSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PomodoroSessionRepository extends JpaRepository<PomodoroSession, Long> {

    List<PomodoroSession> findByUserIdOrderByStartedAtDesc(Long userId);

    List<PomodoroSession> findByTaskId(Long taskId);

    // Tổng số phút tập trung thực tế trong ngày (dùng cho thống kê)
    @Query("SELECT COALESCE(SUM(p.actualFocusMinutes), 0) FROM PomodoroSession p WHERE p.user.id = :userId AND DATE(p.startedAt) = CURRENT_DATE")
    Integer sumActualFocusMinutesToday(Long userId);
}
