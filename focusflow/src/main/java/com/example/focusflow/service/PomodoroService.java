package com.example.focusflow.service;

import com.example.focusflow.dto.PomodoroRequest;
import com.example.focusflow.dto.PomodoroResponse;
import com.example.focusflow.model.PomodoroSession;
import com.example.focusflow.model.Task;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.PomodoroSessionRepository;
import com.example.focusflow.repository.TaskRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PomodoroService {

    private final PomodoroSessionRepository pomodoroRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    // Lấy lịch sử Pomodoro của user
    public List<PomodoroResponse> getByUser(Long userId) {
        return pomodoroRepository.findByUserIdOrderByStartedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Lấy thống kê phút học hôm nay
    public Integer getTodayFocusMinutes(Long userId) {
        return pomodoroRepository.sumActualFocusMinutesToday(userId);
    }

    // Lưu phiên Pomodoro khi kết thúc (cả bấm Done hoặc bỏ giữa chừng)
    @Transactional
    public PomodoroResponse save(Long userId, PomodoroRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Task task = null;
        if (request.getTaskId() != null) {
            task = taskRepository.findById(request.getTaskId()).orElse(null);

            // Tự động cộng pomodoro_count và time_spent vào Task
            if (task != null) {
                task.setPomodoroCount(task.getPomodoroCount() + 1);
                int actualMinutes = request.getActualFocusMinutes() != null
                        ? request.getActualFocusMinutes() : 0;
                task.setTimeSpent(task.getTimeSpent() + actualMinutes);
                taskRepository.save(task);
            }
        }

        PomodoroSession session = new PomodoroSession();
        session.setFocusMinutes(request.getFocusMinutes());
        session.setBreakMinutes(request.getBreakMinutes());
        session.setActualFocusMinutes(request.getActualFocusMinutes());
        session.setStartedAt(request.getStartedAt());
        session.setEndedAt(request.getEndedAt());
        session.setTask(task);
        session.setUser(user);

        return toResponse(pomodoroRepository.save(session));
    }

    public void delete(Long sessionId) {
        pomodoroRepository.deleteById(sessionId);
    }

    private PomodoroResponse toResponse(PomodoroSession p) {
        return PomodoroResponse.builder()
                .id(p.getId())
                .focusMinutes(p.getFocusMinutes())
                .breakMinutes(p.getBreakMinutes())
                .actualFocusMinutes(p.getActualFocusMinutes())
                .startedAt(p.getStartedAt())
                .endedAt(p.getEndedAt())
                .taskId(p.getTask() != null ? p.getTask().getId() : null)
                .taskTitle(p.getTask() != null ? p.getTask().getTitle() : null)
                .userId(p.getUser().getId())
                .build();
    }
}
