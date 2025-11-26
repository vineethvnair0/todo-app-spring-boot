package com.example.todo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "activity_logs")
public class ActivityLog {

    @Id
    private String id;

    private ActionType action;           // CREATE, UPDATE, DELETE
    private EntityType entityType;       // USER, TASK
    private Long entityId;           // ID of the affected entity
    private Long userId;             // Who performed the action
    private LocalDateTime timestamp;
    private String details;
}
