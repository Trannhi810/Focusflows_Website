package com.example.focusflow.repository;

import com.example.focusflow.model.Flashcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findByUserId(Long userId);

    // Lấy các thẻ cần ôn hôm nay hoặc đã quá hạn (Spaced Repetition)
    List<Flashcard> findByUserIdAndNextReviewDateLessThanEqual(Long userId, LocalDate date);

    List<Flashcard> findBySessionId(Long sessionId);
}
