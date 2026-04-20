package com.example.focusflow.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "study_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    // Các phương pháp đã dùng trong session này (ví dụ: "Pomodoro,Feynman")
    private String methods;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<Blurting> blurtings;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<ThreeTwoOne> threeTwoOnes;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<FeynmanNote> feynmanNotes;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    private List<Flashcard> flashcards;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
