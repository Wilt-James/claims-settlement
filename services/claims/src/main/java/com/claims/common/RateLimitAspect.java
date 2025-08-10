package com.claims.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 限流切面
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitAspect {

    private final RateLimitService rateLimitService;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String rateLimitKey = buildRateLimitKey(rateLimit);
        
        boolean allowed = rateLimitService.isAllowed(
            rateLimitKey, 
            rateLimit.maxRequests(), 
            rateLimit.windowMinutes()
        );
        
        if (!allowed) {
            log.warn("Rate limit exceeded for key: {}", rateLimitKey);
            throw new RateLimitExceededException(
                "Rate limit exceeded. Max " + rateLimit.maxRequests() + 
                " requests per " + rateLimit.windowMinutes() + " minutes"
            );
        }
        
        log.debug("Rate limit check passed for key: {}", rateLimitKey);
        return joinPoint.proceed();
    }

    private String buildRateLimitKey(RateLimit rateLimit) {
        StringBuilder keyBuilder = new StringBuilder();
        
        // 基础键
        if (!rateLimit.key().isEmpty()) {
            keyBuilder.append(rateLimit.key());
        } else {
            keyBuilder.append("default");
        }
        
        // 按用户限流
        if (rateLimit.perUser()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                keyBuilder.append(":user:").append(auth.getName());
            } else {
                keyBuilder.append(":user:anonymous");
            }
        }
        
        // 按IP限流
        if (rateLimit.perIp()) {
            String clientIp = getClientIpAddress();
            keyBuilder.append(":ip:").append(clientIp);
        }
        
        return keyBuilder.toString();
    }

    private String getClientIpAddress() {
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        
        if (attributes == null) {
            return "unknown";
        }
        
        HttpServletRequest request = attributes.getRequest();
        
        // 检查代理头
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    public static class RateLimitExceededException extends RuntimeException {
        public RateLimitExceededException(String message) {
            super(message);
        }
    }
}