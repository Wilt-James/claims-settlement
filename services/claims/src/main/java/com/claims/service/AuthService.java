package com.claims.service;

import com.claims.domain.User;
import com.claims.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * 认证服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserService userService;

    /**
     * 用户登录
     */
    public LoginResult login(String username, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            String token = tokenProvider.generateToken(authentication);
            User user = userService.getUserByUsername(username);

            log.info("User logged in successfully: {}", username);

            return LoginResult.success(token, user);
        } catch (AuthenticationException e) {
            log.warn("Login failed for user: {}", username);
            return LoginResult.failure("Invalid username or password");
        }
    }

    /**
     * 用户注册
     */
    public RegisterResult register(String username, String password, String email, String fullName) {
        try {
            User user = userService.createUser(username, password, User.Role.USER, email, fullName);
            log.info("User registered successfully: {}", username);
            return RegisterResult.success(user);
        } catch (RuntimeException e) {
            log.warn("Registration failed for user: {}, error: {}", username, e.getMessage());
            return RegisterResult.failure(e.getMessage());
        }
    }

    /**
     * 验证 Token
     */
    public boolean validateToken(String token) {
        return tokenProvider.validateToken(token);
    }

    /**
     * 从 Token 获取用户名
     */
    public String getUsernameFromToken(String token) {
        return tokenProvider.getUsernameFromToken(token);
    }

    public static class LoginResult {
        private final boolean success;
        private final String token;
        private final User user;
        private final String message;

        private LoginResult(boolean success, String token, User user, String message) {
            this.success = success;
            this.token = token;
            this.user = user;
            this.message = message;
        }

        public static LoginResult success(String token, User user) {
            return new LoginResult(true, token, user, "Login successful");
        }

        public static LoginResult failure(String message) {
            return new LoginResult(false, null, null, message);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getToken() { return token; }
        public User getUser() { return user; }
        public String getMessage() { return message; }
    }

    public static class RegisterResult {
        private final boolean success;
        private final User user;
        private final String message;

        private RegisterResult(boolean success, User user, String message) {
            this.success = success;
            this.user = user;
            this.message = message;
        }

        public static RegisterResult success(User user) {
            return new RegisterResult(true, user, "Registration successful");
        }

        public static RegisterResult failure(String message) {
            return new RegisterResult(false, null, message);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public User getUser() { return user; }
        public String getMessage() { return message; }
    }
}