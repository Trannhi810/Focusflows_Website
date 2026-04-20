package com.example.focusflow.controller;

import com.example.focusflow.model.FeynmanNote;
import com.example.focusflow.service.FeynmanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feynman")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FeynmanController {

    private final FeynmanService feynmanService;

    // GET /api/feynman/session/{sessionId}
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<FeynmanNote>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(feynmanService.getBySession(sessionId));
    }

    // POST /api/feynman/user/{userId}/session/{sessionId}
    @PostMapping("/user/{userId}/session/{sessionId}")
    public ResponseEntity<FeynmanNote> save(
            @PathVariable Long userId,
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(feynmanService.save(
                userId, sessionId,
                body.get("topic"),
                body.get("explanation")));
    }

    // DELETE /api/feynman/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        feynmanService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
