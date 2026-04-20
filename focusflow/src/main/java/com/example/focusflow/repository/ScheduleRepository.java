package com.example.focusflow.repository;

import com.example.focusflow.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    // Lấy tất cả lịch của user (cho Calendar view)
    List<Schedule> findByUserIdOrderByStartTimeAsc(Long userId);

    // Lấy lịch trong khoảng thời gian (ví dụ: tháng hiện tại)
    List<Schedule> findByUserIdAndStartTimeBetweenOrderByStartTimeAsc(
            Long userId, LocalDateTime from, LocalDateTime to);

    // Lấy lịch theo trạng thái
    List<Schedule> findByUserIdAndStatus(Long userId, String status);
}
