package com.claims.config;

import com.claims.domain.User;
import com.claims.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器 - 创建默认用户
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;

    @Override
    public void run(String... args) {
        initializeDefaultUsers();
    }

    private void initializeDefaultUsers() {
        try {
            // 创建管理员用户
            createUserIfNotExists("admin", "admin123", User.Role.ADMIN, 
                "admin@claims.com", "系统管理员");
            
            // 创建业务经理
            createUserIfNotExists("manager", "manager123", User.Role.MANAGER, 
                "manager@claims.com", "业务经理");
            
            // 创建理赔专员
            createUserIfNotExists("agent", "agent123", User.Role.AGENT, 
                "agent@claims.com", "理赔专员");
            
            // 创建测试用户
            createUserIfNotExists("user", "user123", User.Role.USER, 
                "user@claims.com", "测试用户");
            
            log.info("Default users initialized successfully");
            
        } catch (Exception e) {
            log.warn("Some default users may already exist: {}", e.getMessage());
        }
    }

    private void createUserIfNotExists(String username, String password, User.Role role, 
                                     String email, String fullName) {
        try {
            userService.getUserByUsername(username);
            log.debug("User {} already exists, skipping creation", username);
        } catch (RuntimeException e) {
            // User doesn't exist, create it
            userService.createUser(username, password, role, email, fullName);
            log.info("Created default user: {} with role: {}", username, role);
        }
    }
}