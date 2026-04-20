package com.example.focusflow.service;

import com.example.focusflow.dto.StudySessionResponse;
import com.example.focusflow.model.StudySession;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.StudySessionRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository sessionRepository;
    private final UserRepository userRepository;

    public List<StudySessionResponse> getByUser(Long userId) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public StudySessionResponse create(Long userId, String title, String methods) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        StudySession session = StudySession.builder()
                .title(title)
                .methods(methods)
                .user(user)
                .build();

        return toResponse(sessionRepository.save(session));
    }

    public void delete(Long sessionId) {
        sessionRepository.deleteById(sessionId);
    }

    private StudySessionResponse toResponse(StudySession s) {
        return StudySessionResponse.builder()
                .id(s.getId())
                .title(s.getTitle())
                .methods(s.getMethods())
                .createdAt(s.getCreatedAt())
                .blurtingCount(s.getBlurtings() != null ? s.getBlurtings().size() : 0)
                .feynmanCount(s.getFeynmanNotes() != null ? s.getFeynmanNotes().size() : 0)
                .threeTwoOneCount(s.getThreeTwoOnes() != null ? s.getThreeTwoOnes().size() : 0)
                .flashcardCount(s.getFlashcards() != null ? s.getFlashcards().size() : 0)
                .build();
    }
}
