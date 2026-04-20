package com.example.focusflow.controller;

import com.example.focusflow.dto.ScheduleRequest;
import com.example.focusflow.dto.ScheduleResponse;
import com.example.focusflow.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final ScheduleService scheduleService;

    // GET /api/schedules/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ScheduleResponse>> getAll(@PathVariable Long userId) {
        return ResponseEntity.ok(scheduleService.getByUser(userId));
    }

    // GET /api/schedules/user/{userId}/range?from=...&to=...
    @GetMapping("/user/{userId}/range")
    public ResponseEntity<List<ScheduleResponse>> getByRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(scheduleService.getByRange(userId, from, to));
    }

    // POST /api/schedules/user/{userId}
    @PostMapping("/user/{userId}")
    public ResponseEntity<ScheduleResponse> create(
            @PathVariable Long userId,
            @RequestBody ScheduleRequest request) {
        return ResponseEntity.ok(scheduleService.create(userId, request));
    }

    // PUT /api/schedules/{scheduleId}
    @PutMapping("/{scheduleId}")
    public ResponseEntity<ScheduleResponse> update(
            @PathVariable Long scheduleId,
            @RequestBody ScheduleRequest request) {
        return ResponseEntity.ok(scheduleService.update(scheduleId, request));
    }

    // PATCH /api/schedules/{scheduleId}/status?value=Done
    @PatchMapping("/{scheduleId}/status")
    public ResponseEntity<ScheduleResponse> updateStatus(
            @PathVariable Long scheduleId,
            @RequestParam String value) {
        return ResponseEntity.ok(scheduleService.updateStatus(scheduleId, value));
    }

    // DELETE /api/schedules/{scheduleId}
    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> delete(@PathVariable Long scheduleId) {
        scheduleService.delete(scheduleId);
        return ResponseEntity.noContent().build();
    }
}
