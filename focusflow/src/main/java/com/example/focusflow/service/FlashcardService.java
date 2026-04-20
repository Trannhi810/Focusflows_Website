package com.example.focusflow.service;

import com.example.focusflow.dto.FlashcardRequest;
import com.example.focusflow.dto.FlashcardResponse;
import com.example.focusflow.model.Flashcard;
import com.example.focusflow.model.StudySession;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.FlashcardRepository;
import com.example.focusflow.repository.StudySessionRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashcardService {

    private final FlashcardRepository flashcardRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;

    // Lấy tất cả flashcard của user
    public List<FlashcardResponse> getByUser(Long userId) {
        return flashcardRepository.findByUserId(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Chỉ lấy thẻ cần ôn HÔM NAY (Spaced Repetition Queue)
    public List<FlashcardResponse> getDueToday(Long userId) {
        return flashcardRepository
                .findByUserIdAndNextReviewDateLessThanEqual(userId, LocalDate.now())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Tạo flashcard mới
    public FlashcardResponse create(Long userId, FlashcardRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        StudySession session = null;
        if (request.getSessionId() != null) {
            session = studySessionRepository.findById(request.getSessionId()).orElse(null);
        }

        Flashcard card = Flashcard.builder()
                .question(request.getQuestion())
                .answer(request.getAnswer())
                .nextReviewDate(LocalDate.now()) // Ôn ngay hôm nay (lần đầu)
                .reviewCount(0)
                .easeFactor(2.5)
                .interval(1)
                .user(user)
                .session(session)
                .build();

        return toResponse(flashcardRepository.save(card));
    }

    /**
     * Thuật toán SM-2 Spaced Repetition
     * quality: 0-5 (0=Hoàn toàn quên, 3=Nhớ nhưng khó, 5=Nhớ ngay lập tức)
     */
    public FlashcardResponse review(Long cardId, int quality) {
        Flashcard card = flashcardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Flashcard not found: " + cardId));

        // Tính easeFactor mới
        double ef = card.getEaseFactor();
        ef = ef + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        if (ef < 1.3) ef = 1.3; // Ngưỡng tối thiểu

        // Tính interval mới
        int newInterval;
        int reviewCount = card.getReviewCount() + 1;

        if (quality < 3) {
            // Trả lời sai -> reset về ngày mai
            newInterval = 1;
            reviewCount = 0; // Reset streak
        } else if (reviewCount == 1) {
            newInterval = 1;
        } else if (reviewCount == 2) {
            newInterval = 6;
        } else {
            newInterval = (int) Math.round(card.getInterval() * ef);
        }

        card.setEaseFactor(ef);
        card.setInterval(newInterval);
        card.setReviewCount(reviewCount);
        card.setNextReviewDate(LocalDate.now().plusDays(newInterval));

        return toResponse(flashcardRepository.save(card));
    }

    public void delete(Long cardId) {
        flashcardRepository.deleteById(cardId);
    }

    private FlashcardResponse toResponse(Flashcard c) {
        boolean dueToday = c.getNextReviewDate() != null
                && !c.getNextReviewDate().isAfter(LocalDate.now());
        return FlashcardResponse.builder()
                .id(c.getId())
                .question(c.getQuestion())
                .answer(c.getAnswer())
                .nextReviewDate(c.getNextReviewDate())
                .reviewCount(c.getReviewCount())
                .easeFactor(c.getEaseFactor())
                .interval(c.getInterval())
                .sessionId(c.getSession() != null ? c.getSession().getId() : null)
                .createdAt(c.getCreatedAt())
                .dueToday(dueToday)
                .build();
    }
}
