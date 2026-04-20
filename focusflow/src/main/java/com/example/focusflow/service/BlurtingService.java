package com.example.focusflow.service;

import com.example.focusflow.model.Blurting;
import com.example.focusflow.model.StudySession;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.BlurtingRepository;
import com.example.focusflow.repository.StudySessionRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlurtingService {

    private final BlurtingRepository blurtingRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;

    public List<Blurting> getBySession(Long sessionId) {
        return blurtingRepository.findBySessionId(sessionId);
    }

    public Blurting save(Long userId, Long sessionId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        StudySession session = studySessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        Blurting b = new Blurting();
        b.setContent(content);
        b.setCreatedAt(LocalDateTime.now());
        b.setUser(user);
        b.setSession(session);
        return blurtingRepository.save(b);
    }

    public void delete(Long id) {
        blurtingRepository.deleteById(id);
    }
}
