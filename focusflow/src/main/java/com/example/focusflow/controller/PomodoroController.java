package com.example.focusflow.controller;

import com.example.focusflow.dto.PomodoroRequest;
import com.example.focusflow.dto.PomodoroResponse;
import com.example.focusflow.service.PomodoroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pomodoro")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PomodoroController {

    private final PomodoroService pomodoroService;

    // GET /api/pomodoro/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PomodoroResponse>> getAll(@PathVariable Long userId) {
        return ResponseEntity.ok(pomodoroService.getByUser(userId));
    }

    // GET /api/pomodoro/user/{userId}/today  -> Phút học hôm nay (dùng cho Stats widget)
    @GetMapping("/user/{userId}/today")
    public ResponseEntity<Map<String, Integer>> getTodayMinutes(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("focusMinutes", pomodoroService.getTodayFocusMinutes(userId)));
    }

    // POST /api/pomodoro/user/{userId}       -> Lưu phiên Pomodoro khi kết thúc
    @PostMapping("/user/{userId}")
    public ResponseEntity<PomodoroResponse> save(
            @PathVariable Long userId,
            @RequestBody PomodoroRequest request) {
        return ResponseEntity.ok(pomodoroService.save(userId, request));
    }

    // DELETE /api/pomodoro/{sessionId}
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> delete(@PathVariable Long sessionId) {
        pomodoroService.delete(sessionId);
        return ResponseEntity.noContent().build();
    }
}
