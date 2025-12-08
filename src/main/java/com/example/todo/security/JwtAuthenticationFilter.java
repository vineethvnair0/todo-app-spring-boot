package com.example.todo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    private final CustomUserDetailsService customUserDetailsService;

    private final static String AUTH_HEADER = "Authorization";
    private final static String AUTH_HEADER_STARTER = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Extract the "Authorization" header from the incoming HTTP request
        String authHeader = request.getHeader(AUTH_HEADER);

        // Initialize variables to store the JWT token and username
        String token = null;
        String username = null;

        // Check if Authorization header exists and starts with "Bearer "
        if (authHeader != null && authHeader.startsWith( AUTH_HEADER_STARTER)) {
            // Extract the JWT token by removing "Bearer " prefix (7 characters)
            token = authHeader.substring(7);

            // Wrap token extraction in try-catch to handle invalid/malformed tokens
            try {
                // Extract username from the JWT token using JwtUtil
                username = jwtUtil.extractUsername(token);
            } catch (Exception e) {
                // Log or handle exception if token is invalid/expired
                // (Optional: you can add logging here)
            }
        }

        // Check if username was extracted AND no authentication exists in SecurityContext yet
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load user details from database using the username
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

            // Validate the JWT token against the loaded user details
            if (jwtUtil.validateToken(token, userDetails.getUsername())) {

                // Create an authentication token with user details and authorities
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,                    // Principal (authenticated user)
                        null,                          // Credentials (not needed after auth)
                        userDetails.getAuthorities()   // User's roles/permissions
                );

                // Add additional request details (IP address, session ID, etc.) to the auth token
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set the authentication in Spring Security's context (marks user as authenticated)
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Continue the filter chain to pass the request to the next filter or controller
        filterChain.doFilter(request, response);
    }


}
