package com.example.todo.service;

import com.example.todo.model.ActionType;
import com.example.todo.model.ActivityLog;
import com.example.todo.model.EntityType;
import com.example.todo.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ActivityLogService {
    private final ActivityLogRepository activityLogRepository;

    @Async
    public void logActivity(ActionType action, EntityType entityType, Long entityId, Long userId, String details) {
        ActivityLog log = ActivityLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .userId(userId)
                .timestamp(LocalDateTime.now())
                .details(details)
                .build();

        activityLogRepository.save(log);
    }

    public Page<ActivityLog> getUserActivityLogs(Long userId, Pageable pageable) {
        return activityLogRepository.findByUserId(userId, pageable);
    }

    public Page<ActivityLog> getEntityActivityLogs(EntityType entityType, Long entityId, Pageable pageable) {
        return activityLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
    }

    public Page<ActivityLog> getAllActivityLogs(Pageable pageable) {
        return activityLogRepository.findAll(pageable);
    }
}
