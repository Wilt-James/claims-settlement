package com.claims.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 限流服务 - 基于缓存的简单限流实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitService {

    private final CacheManager cacheManager;
    private static final String RATE_LIMIT_CACHE = "rateLimit";

    /**
     * 检查是否超过限流
     */
    public boolean isAllowed(String key, int maxRequests, int windowMinutes) {
        Cache cache = cacheManager.getCache(RATE_LIMIT_CACHE);
        if (cache == null) {
            log.warn("Rate limit cache not available, allowing request");
            return true;
        }

        String timeWindow = getCurrentTimeWindow(windowMinutes);
        String rateLimitKey = key + ":" + timeWindow;

        Cache.ValueWrapper wrapper = cache.get(rateLimitKey);
        AtomicInteger counter;

        if (wrapper == null) {
            counter = new AtomicInteger(1);
            cache.put(rateLimitKey, counter);
            log.debug("First request in window for key: {}", rateLimitKey);
            return true;
        } else {
            counter = (AtomicInteger) wrapper.get();
            int currentCount = counter.incrementAndGet();
            cache.put(rateLimitKey, counter);
            
            boolean allowed = currentCount <= maxRequests;
            log.debug("Request count for key {}: {}/{}, allowed: {}", 
                    rateLimitKey, currentCount, maxRequests, allowed);
            
            return allowed;
        }
    }

    /**
     * 获取当前时间窗口
     */
    private String getCurrentTimeWindow(int windowMinutes) {
        LocalDateTime now = LocalDateTime.now();
        // 将时间对齐到窗口边界
        int alignedMinute = (now.getMinute() / windowMinutes) * windowMinutes;
        LocalDateTime windowStart = now.withMinute(alignedMinute).withSecond(0).withNano(0);
        
        return windowStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm"));
    }

    /**
     * 获取剩余请求次数
     */
    public int getRemainingRequests(String key, int maxRequests, int windowMinutes) {
        Cache cache = cacheManager.getCache(RATE_LIMIT_CACHE);
        if (cache == null) {
            return maxRequests;
        }

        String timeWindow = getCurrentTimeWindow(windowMinutes);
        String rateLimitKey = key + ":" + timeWindow;

        Cache.ValueWrapper wrapper = cache.get(rateLimitKey);
        if (wrapper == null) {
            return maxRequests;
        }

        AtomicInteger counter = (AtomicInteger) wrapper.get();
        return Math.max(0, maxRequests - counter.get());
    }

    /**
     * 重置限流计数
     */
    public void resetLimit(String key) {
        Cache cache = cacheManager.getCache(RATE_LIMIT_CACHE);
        if (cache != null) {
            // 清除所有相关的时间窗口
            cache.evict(key);
            log.info("Reset rate limit for key: {}", key);
        }
    }
}