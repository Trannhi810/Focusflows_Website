package com.example.focusflow.service;

import com.example.focusflow.dto.TaskRequest;
import com.example.focusflow.dto.TaskResponse;
import com.example.focusflow.model.Category;
import com.example.focusflow.model.Task;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.CategoryRepository;
import com.example.focusflow.repository.TaskRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    // =========================================================
    // Lấy danh sách task của user (dùng cho Kanban Board)
    // =========================================================
    public List<TaskResponse> getByUser(Long userId) {
        return taskRepository.findByUserIdOrderByPositionAsc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Lấy danh sách task theo status (dùng để render từng cột Kanban)
    // =========================================================
    public List<TaskResponse> getByUserAndStatus(Long userId, String status) {
        return taskRepository.findByUserIdAndStatusOrderByPositionAsc(userId, status)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // Tạo task mới
    // =========================================================
    public TaskResponse create(Long userId, TaskRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found: " + request.getCategoryId()));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : "TODO")
                .priority(request.getPriority() != null ? request.getPriority() : "Medium")
                .position(request.getPosition() != null ? request.getPosition() : 0)
                .dueDate(request.getDueDate())
                .user(user)
                .category(category)
                .build();

        return toResponse(taskRepository.save(task));
    }

    // =========================================================
    // Cập nhật task (dùng khi sửa nội dung Card)
    // =========================================================
    public TaskResponse update(Long taskId, TaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));

        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getPosition() != null) task.setPosition(request.getPosition());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            task.setCategory(category);
        }

        return toResponse(taskRepository.save(task));
    }

    // =========================================================
    // Đánh dấu hoàn thành (kéo sang cột DONE trên Kanban)
    // =========================================================
    public TaskResponse markAsDone(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));

        task.setStatus("DONE");
        task.setCompletedAt(LocalDateTime.now());

        return toResponse(taskRepository.save(task));
    }

    // =========================================================
    // Cập nhật vị trí sau khi kéo thả Kanban (Drag & Drop)
    // =========================================================
    public TaskResponse updatePosition(Long taskId, String newStatus, Integer newPosition) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));

        task.setStatus(newStatus);
        task.setPosition(newPosition);

        // Nếu kéo vào cột DONE -> tự động đánh dấu completedAt
        if ("DONE".equals(newStatus) && task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        }

        return toResponse(taskRepository.save(task));
    }

    // =========================================================
    // Xóa task
    // =========================================================
    public void delete(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new RuntimeException("Task not found: " + taskId);
        }
        taskRepository.deleteById(taskId);
    }

    // =========================================================
    // Helper: Map Entity -> DTO (tập trung ở Service, không ở Controller)
    // =========================================================
    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .position(task.getPosition())
                .dueDate(task.getDueDate())
                .completedAt(task.getCompletedAt())
                .pomodoroCount(task.getPomodoroCount())
                .timeSpent(task.getTimeSpent())
                .categoryId(task.getCategory() != null ? task.getCategory().getId() : null)
                .categoryName(task.getCategory() != null ? task.getCategory().getName() : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
