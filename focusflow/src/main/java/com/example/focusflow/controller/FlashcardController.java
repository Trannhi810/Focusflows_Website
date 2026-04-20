package com.example.focusflow.controller;

import com.example.focusflow.dto.FlashcardRequest;
import com.example.focusflow.dto.FlashcardResponse;
import com.example.focusflow.service.FlashcardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flashcards")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FlashcardController {

    private final FlashcardService flashcardService;

    // GET /api/flashcards/user/{userId}          -> Tất cả flashcard
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FlashcardResponse>> getAll(@PathVariable Long userId) {
        return ResponseEntity.ok(flashcardService.getByUser(userId));
    }

    // GET /api/flashcards/user/{userId}/due      -> Thẻ cần ôn hôm nay (Spaced Repetition Queue)
    @GetMapping("/user/{userId}/due")
    public ResponseEntity<List<FlashcardResponse>> getDueToday(@PathVariable Long userId) {
        return ResponseEntity.ok(flashcardService.getDueToday(userId));
    }

    // POST /api/flashcards/user/{userId}         -> Tạo flashcard mới
    @PostMapping("/user/{userId}")
    public ResponseEntity<FlashcardResponse> create(
            @PathVariable Long userId,
            @RequestBody FlashcardRequest request) {
        return ResponseEntity.ok(flashcardService.create(userId, request));
    }

    // PATCH /api/flashcards/{cardId}/review?quality=4  -> Ôn tập, cập nhật SM-2
    @PatchMapping("/{cardId}/review")
    public ResponseEntity<FlashcardResponse> review(
            @PathVariable Long cardId,
            @RequestParam int quality) {
        return ResponseEntity.ok(flashcardService.review(cardId, quality));
    }

    // DELETE /api/flashcards/{cardId}
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> delete(@PathVariable Long cardId) {
        flashcardService.delete(cardId);
        return ResponseEntity.noContent().build();
    }
}
