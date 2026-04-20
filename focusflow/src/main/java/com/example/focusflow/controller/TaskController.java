package com.example.focusflow.controller;

import com.example.focusflow.dto.TaskRequest;
import com.example.focusflow.dto.TaskResponse;
import com.example.focusflow.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // GET /api/tasks/user/{userId}         -> Lấy tất cả task (Kanban Board)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponse>> getAllByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getByUser(userId));
    }

    // GET /api/tasks/user/{userId}/status/{status}  -> Lấy task theo cột Kanban
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<TaskResponse>> getByStatus(
            @PathVariable Long userId,
            @PathVariable String status) {
        return ResponseEntity.ok(taskService.getByUserAndStatus(userId, status));
    }

    // POST /api/tasks/user/{userId}        -> Tạo task mới
    @PostMapping("/user/{userId}")
    public ResponseEntity<TaskResponse> create(
            @PathVariable Long userId,
            @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.create(userId, request));
    }

    // PUT /api/tasks/{taskId}              -> Cập nhật nội dung task
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> update(
            @PathVariable Long taskId,
            @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.update(taskId, request));
    }

    // PATCH /api/tasks/{taskId}/done       -> Đánh dấu hoàn thành
    @PatchMapping("/{taskId}/done")
    public ResponseEntity<TaskResponse> markAsDone(@PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.markAsDone(taskId));
    }

    // PATCH /api/tasks/{taskId}/move       -> Kéo thả Kanban (Drag & Drop)
    @PatchMapping("/{taskId}/move")
    public ResponseEntity<TaskResponse> move(
            @PathVariable Long taskId,
            @RequestParam String status,
            @RequestParam Integer position) {
        return ResponseEntity.ok(taskService.updatePosition(taskId, status, position));
    }

    // DELETE /api/tasks/{taskId}           -> Xóa task
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@PathVariable Long taskId) {
        taskService.delete(taskId);
        return ResponseEntity.noContent().build();
    }
}
