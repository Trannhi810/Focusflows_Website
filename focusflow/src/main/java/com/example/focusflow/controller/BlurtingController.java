package com.example.focusflow.controller;

import com.example.focusflow.model.Blurting;
import com.example.focusflow.service.BlurtingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blurting")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BlurtingController {

    private final BlurtingService blurtingService;

    // GET /api/blurting/session/{sessionId}
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<Blurting>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(blurtingService.getBySession(sessionId));
    }

    // POST /api/blurting/user/{userId}/session/{sessionId}
    @PostMapping("/user/{userId}/session/{sessionId}")
    public ResponseEntity<Blurting> save(
            @PathVariable Long userId,
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(blurtingService.save(userId, sessionId, body.get("content")));
    }

    // DELETE /api/blurting/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        blurtingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
