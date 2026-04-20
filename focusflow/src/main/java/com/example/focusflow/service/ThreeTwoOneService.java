package com.example.focusflow.service;

import com.example.focusflow.model.StudySession;
import com.example.focusflow.model.ThreeTwoOne;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.StudySessionRepository;
import com.example.focusflow.repository.ThreeTwoOneRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ThreeTwoOneService {

    private final ThreeTwoOneRepository threeTwoOneRepository;
    private final UserRepository userRepository;
    private final StudySessionRepository studySessionRepository;

    public List<ThreeTwoOne> getBySession(Long sessionId) {
        return threeTwoOneRepository.findBySessionId(sessionId);
    }

    public ThreeTwoOne save(Long userId, Long sessionId,
                             String threeThings, String twoInteresting, String oneQuestion) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        StudySession session = studySessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        ThreeTwoOne entry = new ThreeTwoOne();
        entry.setThreeThings(threeThings);
        entry.setTwoInteresting(twoInteresting);
        entry.setOneQuestion(oneQuestion);
        entry.setCreatedAt(LocalDateTime.now());
        entry.setUser(user);
        entry.setSession(session);
        return threeTwoOneRepository.save(entry);
    }

    public void delete(Long id) {
        threeTwoOneRepository.deleteById(id);
    }
}
