package com.example.todo.service;

import com.example.todo.model.*;
import com.example.todo.repository.TaskRepository;
import com.example.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    @CachePut(value = "tasks", key = "#result.id")
    public Task createTask(Task task) {
       User user = getUser(task.getUser().getId());
       task.setUser(user);
       Task savedTask = taskRepository.save(task);
       activityLogService.logActivity(ActionType.CREATE,
               EntityType.TASK,
               savedTask.getId(),
               savedTask.getUser().getId(),
               "Task created by : "+savedTask.getUser().getUserName()
               );
       return savedTask;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Cacheable(value = "tasks", key = "#id")
    public Task getTaskById(Long id) {
        Optional<Task> task = taskRepository.findById(id);
        if (task.isPresent()){
            return task.get();
        } else {
            throw new RuntimeException("Error finding task with id : "+ id);
        }
    }

    public Page<Task> getTasksByUser(Long userId, Pageable pageable) {
        User user = getUser(userId);
        return taskRepository.findByUser(user, pageable);
    }

    public User getUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()){
            return user.get();
        } else {
            throw new RuntimeException("User is not present");
        }
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByTaskStatus(status);
    }

    public Page<Task> searchTasks(String searchTerm, Pageable pageable) {
        return taskRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase
                (searchTerm, searchTerm, pageable);
    }

    @CachePut(value = "tasks", key = "#id")
    public Task updateTask(Long id, Task updatedTask) {
        Task task = getTaskById(id);
        task.setTitle(updatedTask.getTitle());
        task.setDescription(updatedTask.getDescription());
        task.setTaskStatus(updatedTask.getTaskStatus());
        task.setTaskPriority(updatedTask.getTaskPriority());
        task.setDueDate(updatedTask.getDueDate());
        Task savedTask = taskRepository.save(task);
        activityLogService.logActivity(ActionType.UPDATE,
                EntityType.TASK,
                savedTask.getId(),
                savedTask.getUser().getId(),
                "Task updated by : "+savedTask.getUser().getUserName()
        );
        return savedTask;

    }

    @CacheEvict(value = "tasks", key = "#id")
    public void deleteTask(Long id) {
        Task task = getTaskById(id);
        activityLogService.logActivity(ActionType.DELETE,
                EntityType.TASK,
                task.getId(),
                task.getUser().getId(),
                "Task deleted by : "+task.getUser().getUserName()
        );
        taskRepository.delete(task);
    }

}
