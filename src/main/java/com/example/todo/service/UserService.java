package com.example.todo.service;

import com.example.todo.exception.DuplicateResourceException;
import com.example.todo.exception.ResourceNotFoundException;
import com.example.todo.model.ActionType;
import com.example.todo.model.EntityType;
import com.example.todo.model.User;
import com.example.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final RedisTemplate<String, User> userRedisTemplate;

    private static final Duration CACHE_TTL = Duration.ofHours(1);
    private static final String CACHE_KEY_PREFIX = "user:";


    public User createUser(User user) {
        if (userRepository.existsByUserName(user.getUserName())) {
            throw new DuplicateResourceException("Username already exists: " + user.getUserName());
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + user.getEmail());
        }
        User savedUser = userRepository.save(user);
        activityLogService.logActivity(ActionType.CREATE, EntityType.USER, savedUser.getId(), savedUser.getId(), "User created: " + savedUser.getUserName());

        // Cache the new user
        String cacheKey = CACHE_KEY_PREFIX + savedUser.getId();
        userRedisTemplate.opsForValue().set(cacheKey, savedUser, CACHE_TTL);

        return savedUser;
    }

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public User getUserById(Long id) {

        // 1. Check cache first
        String cacheKey = CACHE_KEY_PREFIX + id;
        User cachedUser = userRedisTemplate.opsForValue().get(cacheKey);

        if (cachedUser != null) {
            System.out.println("Cache HIT for user: " + id);
            return cachedUser;
        }

        // 2. Cache miss - query database
        Optional<User> user = userRepository.findById(id);
        User foundUser =  getUser(user,  String.valueOf(id));

        // 3. Store in cache
        userRedisTemplate.opsForValue().set(cacheKey, foundUser, CACHE_TTL);

        return foundUser;
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);

        // Evict from cache
        String cacheKey = CACHE_KEY_PREFIX + id;
        userRedisTemplate.delete(cacheKey);

        activityLogService.logActivity(
                ActionType.DELETE,
                EntityType.USER,
                id,
                id,
                "User deleted: " + user.getUserName()
        );
    }

    public User getUserByUsername(String username) {
        Optional<User> user = userRepository.findByUserName(username);
        return getUser(user, username);
    }

    public User getUserByEmail(String email) {
        Optional<User> user = userRepository.findByEmail(email);
        return getUser(user, email);
    }

    private User getUser(Optional<User> user, String errorField) {
        return user.orElseThrow(() -> new ResourceNotFoundException("User not found with field: " + errorField));
    }

    public User updateUser(Long id, User updatedUser) {
        User existingUser = getUserById(id);

        // Only check for duplicates if the value is actually changing
        if (!existingUser.getUserName().equals(updatedUser.getUserName())
                && userRepository.existsByUserName(updatedUser.getUserName())) {
            throw new DuplicateResourceException("Username already exists");
        }

        if (!existingUser.getEmail().equals(updatedUser.getEmail())
                && userRepository.existsByEmail(updatedUser.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        existingUser.setUserName(updatedUser.getUserName());
        existingUser.setEmail(updatedUser.getEmail());

        User savedUser = userRepository.save(existingUser);

        // Evict old cache and store updated user
        String cacheKey = CACHE_KEY_PREFIX + id;
        userRedisTemplate.opsForValue().set(cacheKey, savedUser, CACHE_TTL);

        activityLogService.logActivity(
                ActionType.UPDATE,
                EntityType.USER,
                id,
                id,
                "User updated: " + savedUser.getUserName()
        );
        return savedUser;
    }
}
