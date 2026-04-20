package com.example.focusflow.controller;

import com.example.focusflow.model.ThreeTwoOne;
import com.example.focusflow.service.ThreeTwoOneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/three-two-one")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ThreeTwoOneController {

    private final ThreeTwoOneService threeTwoOneService;

    // GET /api/three-two-one/session/{sessionId}
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<ThreeTwoOne>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(threeTwoOneService.getBySession(sessionId));
    }

    // POST /api/three-two-one/user/{userId}/session/{sessionId}
    @PostMapping("/user/{userId}/session/{sessionId}")
    public ResponseEntity<ThreeTwoOne> save(
            @PathVariable Long userId,
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(threeTwoOneService.save(
                userId, sessionId,
                body.get("threeThings"),
                body.get("twoInteresting"),
                body.get("oneQuestion")));
    }

    // DELETE /api/three-two-one/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        threeTwoOneService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
