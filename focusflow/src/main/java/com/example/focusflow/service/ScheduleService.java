package com.example.focusflow.service;

import com.example.focusflow.dto.ScheduleRequest;
import com.example.focusflow.dto.ScheduleResponse;
import com.example.focusflow.model.Schedule;
import com.example.focusflow.model.StudySession;
import com.example.focusflow.model.Task;
import com.example.focusflow.model.User;
import com.example.focusflow.repository.ScheduleRepository;
import com.example.focusflow.repository.StudySessionRepository;
import com.example.focusflow.repository.TaskRepository;
import com.example.focusflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final StudySessionRepository studySessionRepository;

    // Lấy tất cả event cho Calendar
    public List<ScheduleResponse> getByUser(Long userId) {
        return scheduleRepository.findByUserIdOrderByStartTimeAsc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Lấy event trong khoảng thời gian (dùng khi scroll Calendar sang tháng khác)
    public List<ScheduleResponse> getByRange(Long userId, LocalDateTime from, LocalDateTime to) {
        return scheduleRepository
                .findByUserIdAndStartTimeBetweenOrderByStartTimeAsc(userId, from, to)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Tạo event mới (kéo thả task vào Calendar hoặc tạo tay)
    public ScheduleResponse create(Long userId, ScheduleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Task task = null;
        if (request.getTaskId() != null) {
            task = taskRepository.findById(request.getTaskId()).orElse(null);
        }

        StudySession session = null;
        if (request.getSessionId() != null) {
            session = studySessionRepository.findById(request.getSessionId()).orElse(null);
        }

        Schedule schedule = Schedule.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .color(request.getColor() != null ? request.getColor() : "#3788d8")
                .isAllDay(request.getIsAllDay() != null ? request.getIsAllDay() : false)
                .recurrenceRule(request.getRecurrenceRule())
                .status(request.getStatus() != null ? request.getStatus() : "Planned")
                .user(user)
                .task(task)
                .session(session)
                .build();

        return toResponse(scheduleRepository.save(schedule));
    }

    // Cập nhật event (kéo thả để đổi giờ trên Calendar)
    public ScheduleResponse update(Long scheduleId, ScheduleRequest request) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found: " + scheduleId));

        if (request.getTitle() != null) schedule.setTitle(request.getTitle());
        if (request.getDescription() != null) schedule.setDescription(request.getDescription());
        if (request.getStartTime() != null) schedule.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) schedule.setEndTime(request.getEndTime());
        if (request.getColor() != null) schedule.setColor(request.getColor());
        if (request.getIsAllDay() != null) schedule.setIsAllDay(request.getIsAllDay());
        if (request.getRecurrenceRule() != null) schedule.setRecurrenceRule(request.getRecurrenceRule());
        if (request.getStatus() != null) schedule.setStatus(request.getStatus());

        return toResponse(scheduleRepository.save(schedule));
    }

    // Đánh dấu Done/Missed
    public ScheduleResponse updateStatus(Long scheduleId, String status) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found: " + scheduleId));
        schedule.setStatus(status);
        return toResponse(scheduleRepository.save(schedule));
    }

    public void delete(Long scheduleId) {
        if (!scheduleRepository.existsById(scheduleId)) {
            throw new RuntimeException("Schedule not found: " + scheduleId);
        }
        scheduleRepository.deleteById(scheduleId);
    }

    private ScheduleResponse toResponse(Schedule s) {
        return ScheduleResponse.builder()
                .id(s.getId())
                .title(s.getTitle())
                .description(s.getDescription())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .color(s.getColor())
                .isAllDay(s.getIsAllDay())
                .recurrenceRule(s.getRecurrenceRule())
                .status(s.getStatus())
                .taskId(s.getTask() != null ? s.getTask().getId() : null)
                .taskTitle(s.getTask() != null ? s.getTask().getTitle() : null)
                .sessionId(s.getSession() != null ? s.getSession().getId() : null)
                .createdAt(s.getCreatedAt())
                .build();
    }
}
