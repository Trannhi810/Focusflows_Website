package com.example.focusflow.service;

import com.example.focusflow.model.FeynmanNote;
import com.example.focusflow.model.StudySession;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.FeynmanRepository;
import com.example.focusflow.repository.StudySessionRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeynmanService {

    private final FeynmanRepository feynmanRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;

    public List<FeynmanNote> getBySession(Long sessionId) {
        return feynmanRepository.findBySessionId(sessionId);
    }

    public FeynmanNote save(Long userId, Long sessionId, String topic, String explanation) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        StudySession session = studySessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        FeynmanNote note = new FeynmanNote();
        note.setTopic(topic);
        note.setExplanation(explanation);
        note.setCreatedAt(LocalDateTime.now());
        note.setUser(user);
        note.setSession(session);
        return feynmanRepository.save(note);
    }

    public void delete(Long id) {
        feynmanRepository.deleteById(id);
    }
}
