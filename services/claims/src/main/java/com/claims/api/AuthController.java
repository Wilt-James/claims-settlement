package com.claims.api;

import com.claims.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证 REST 接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        AuthService.LoginResult result = authService.login(request.getUsername(), request.getPassword());
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(new LoginResponse(
                result.getToken(),
                result.getUser().getUsername(),
                result.getUser().getRole().name(),
                result.getUser().getFullName()
            ));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(result.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        AuthService.RegisterResult result = authService.register(
            request.getUsername(),
            request.getPassword(),
            request.getEmail(),
            request.getFullName()
        );
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(new RegisterResponse(
                result.getUser().getId().toString(),
                result.getUser().getUsername(),
                "Registration successful"
            ));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(result.getMessage()));
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestBody TokenRequest request) {
        boolean valid = authService.validateToken(request.getToken());
        
        if (valid) {
            String username = authService.getUsernameFromToken(request.getToken());
            return ResponseEntity.ok(new TokenValidationResponse(true, username));
        } else {
            return ResponseEntity.ok(new TokenValidationResponse(false, null));
        }
    }

    // Request/Response DTOs
    public static class LoginRequest {
        private String username;
        private String password;
        
        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String fullName;
        
        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
    }

    public static class TokenRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    public static class LoginResponse {
        private final String token;
        private final String username;
        private final String role;
        private final String fullName;
        
        public LoginResponse(String token, String username, String role, String fullName) {
            this.token = token;
            this.username = username;
            this.role = role;
            this.fullName = fullName;
        }
        
        // Getters
        public String getToken() { return token; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public String getFullName() { return fullName; }
    }

    public static class RegisterResponse {
        private final String id;
        private final String username;
        private final String message;
        
        public RegisterResponse(String id, String username, String message) {
            this.id = id;
            this.username = username;
            this.message = message;
        }
        
        // Getters
        public String getId() { return id; }
        public String getUsername() { return username; }
        public String getMessage() { return message; }
    }

    public static class TokenValidationResponse {
        private final boolean valid;
        private final String username;
        
        public TokenValidationResponse(boolean valid, String username) {
            this.valid = valid;
            this.username = username;
        }
        
        // Getters
        public boolean isValid() { return valid; }
        public String getUsername() { return username; }
    }

    public static class ErrorResponse {
        private final String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() { return message; }
    }
}