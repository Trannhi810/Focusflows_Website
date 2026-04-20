package com.example.focusflow.controller;

import com.example.focusflow.dto.StudySessionResponse;
import com.example.focusflow.service.StudySessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-sessions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudySessionController {

    private final StudySessionService studySessionService;

    // GET /api/study-sessions/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<StudySessionResponse>> getAll(@PathVariable Long userId) {
        return ResponseEntity.ok(studySessionService.getByUser(userId));
    }

    // POST /api/study-sessions/user/{userId}
    @PostMapping("/user/{userId}")
    public ResponseEntity<StudySessionResponse> create(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(studySessionService.create(
                userId,
                body.get("title"),
                body.get("methods")));
    }

    // DELETE /api/study-sessions/{sessionId}
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> delete(@PathVariable Long sessionId) {
        studySessionService.delete(sessionId);
        return ResponseEntity.noContent().build();
    }
}
