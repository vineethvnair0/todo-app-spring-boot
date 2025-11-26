package com.example.todo.repository;

import com.example.todo.model.ActionType;
import com.example.todo.model.ActivityLog;
import com.example.todo.model.EntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityLogRepository extends MongoRepository<ActivityLog, String> {

    // Find all logs for a specific user
    Page<ActivityLog> findByUserId(Long userId, Pageable pageable);

    // Find logs by entity type (USER, TASK)
    Page<ActivityLog> findByEntityType(EntityType entityType, Pageable pageable);

    // Find logs by action (CREATE, UPDATE, DELETE)
    Page<ActivityLog> findByAction(ActionType action, Pageable pageable);

    // Find logs for a specific entity
    Page<ActivityLog> findByEntityTypeAndEntityId(EntityType entityType, Long entityId, Pageable pageable);
}
