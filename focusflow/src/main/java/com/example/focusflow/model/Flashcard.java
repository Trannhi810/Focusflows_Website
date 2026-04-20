package com.example.focusflow.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "flashcards")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String question;

    @Column(columnDefinition = "TEXT")
    private String answer;

    // Ngày ôn tập tiếp theo (tính bởi thuật toán SM-2)
    private LocalDate nextReviewDate;

    // Số lần đã ôn tập
    @Builder.Default
    private Integer reviewCount = 0;

    // Hệ số dễ (SM-2: 1.3 - 2.5+). Càng cao -> khoảng cách ôn càng dài
    @Builder.Default
    private Double easeFactor = 2.5;

    // Khoảng cách hiện tại giữa các lần ôn (số ngày)
    @Builder.Default
    private Integer interval = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private StudySession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
