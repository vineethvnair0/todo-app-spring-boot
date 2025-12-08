package com.example.todo.service;

import com.example.todo.dto.AuthResponse;
import com.example.todo.dto.LoginRequest;
import com.example.todo.dto.RegisterRequest;
import com.example.todo.exception.DuplicateResourceException;
import com.example.todo.model.User;
import com.example.todo.repository.UserRepository;
import com.example.todo.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String EXCEPTION_MESSAGE = "Invalid username or password";
    private final UserRepository userRepository;

    private final JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUserName(request.getUserName())) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("Email already exists");
        }
        User user = User.builder()
                .userName(request.getUserName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();
        User savedUser = userRepository.save(user);
        return getAuthResponse(savedUser);
    }

    public AuthResponse login(LoginRequest loginRequest) {
        User savedUser = userRepository.findByUserName(loginRequest.getUserName())
                .orElseThrow(() -> new BadCredentialsException(EXCEPTION_MESSAGE));
        if (!passwordEncoder.matches(loginRequest.getPassword(), savedUser.getPassword())) {
            throw new BadCredentialsException(EXCEPTION_MESSAGE);
        }
        return getAuthResponse(savedUser);

    }

    private AuthResponse getAuthResponse(User savedUser) {
        AuthResponse authResponse = AuthResponse.builder()
                .token(jwtUtil.generateToken(savedUser.getUserName()))
                .userName(savedUser.getUserName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
        return authResponse;
    }
}
