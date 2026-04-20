package com.example.focusflow.repository;

import com.example.focusflow.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Lấy tất cả task của user, sắp xếp theo position (dùng cho Kanban Board)
    List<Task> findByUserIdOrderByPositionAsc(Long userId);

    // Lấy task theo user + status (render từng cột Kanban riêng)
    List<Task> findByUserIdAndStatusOrderByPositionAsc(Long userId, String status);
}
