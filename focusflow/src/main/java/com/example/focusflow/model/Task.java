package com.example.focusflow.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Kanban status: BACKLOG, TODO, DOING, DONE
    @Builder.Default
    @Column(nullable = false)
    private String status = "TODO";

    // Trello-style priority: Low, Medium, High
    @Builder.Default
    private String priority = "Medium";

    // Vị trí trong cột Kanban (để sắp xếp khi kéo thả)
    @Builder.Default
    private Integer position = 0;

    private LocalDate dueDate;

    private LocalDateTime completedAt;

    @Builder.Default
    private Integer pomodoroCount = 0;

    @Builder.Default
    private Integer timeSpent = 0; // phút

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
