package com.example.todo.controller;

import com.example.todo.model.ActivityLog;
import com.example.todo.model.EntityType;
import com.example.todo.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activity-logs")
@RequiredArgsConstructor
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    @GetMapping
    public Page<ActivityLog> getAllActivityLog(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return activityLogService.getAllActivityLogs(pageable);
    }

    @GetMapping("/user/{userId}")
    public Page<ActivityLog> getAllActivityLogByUser(@PathVariable Long userId, @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return activityLogService.getUserActivityLogs(userId, pageable);
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    public Page<ActivityLog> getActivityLogForEntity(@PathVariable String entityType, @PathVariable Long entityId,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return activityLogService.getEntityActivityLogs(EntityType.valueOf(entityType.toUpperCase()), entityId, pageable);
    }
}
