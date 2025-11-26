package com.example.todo.repository;

import com.example.todo.model.Task;
import com.example.todo.model.TaskPriority;
import com.example.todo.model.TaskStatus;
import com.example.todo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByUser(User user, Pageable pageable);
    List<Task> findByTaskStatus(TaskStatus status);
    List<Task> findByTaskPriority(TaskPriority priority);
    List<Task> findByUserAndTaskStatus(User user, TaskStatus status);
    Page<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title,
                                                                                String description,
                                                                                Pageable pageable);
}
