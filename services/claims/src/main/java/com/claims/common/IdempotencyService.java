package com.claims.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.Callable;

/**
 * 幂等性服务 - 防止重复操作
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyService {

    private final CacheManager cacheManager;
    private static final String IDEMPOTENCY_CACHE = "idempotency";
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    /**
     * 执行幂等操作
     */
    public <T> T executeIdempotent(String idempotencyKey, Callable<T> operation) {
        Cache cache = cacheManager.getCache(IDEMPOTENCY_CACHE);
        if (cache == null) {
            throw new RuntimeException("Idempotency cache not available");
        }

        // 检查是否已经执行过
        Cache.ValueWrapper existingResult = cache.get(idempotencyKey);
        if (existingResult != null) {
            log.info("Returning cached result for idempotency key: {}", idempotencyKey);
            @SuppressWarnings("unchecked")
            T cachedResult = (T) existingResult.get();
            return cachedResult;
        }

        try {
            // 执行操作
            T result = operation.call();
            
            // 缓存结果
            cache.put(idempotencyKey, result);
            log.info("Cached result for idempotency key: {}", idempotencyKey);
            
            return result;
        } catch (Exception e) {
            log.error("Error executing idempotent operation for key: {}", idempotencyKey, e);
            throw new RuntimeException("Operation failed", e);
        }
    }

    /**
     * 生成幂等键
     */
    public String generateKey(String operation, String... params) {
        return operation + ":" + String.join(":", params);
    }

    /**
     * 检查操作是否已执行
     */
    public boolean isAlreadyExecuted(String idempotencyKey) {
        Cache cache = cacheManager.getCache(IDEMPOTENCY_CACHE);
        return cache != null && cache.get(idempotencyKey) != null;
    }

    /**
     * 清除幂等键
     */
    public void clearKey(String idempotencyKey) {
        Cache cache = cacheManager.getCache(IDEMPOTENCY_CACHE);
        if (cache != null) {
            cache.evict(idempotencyKey);
            log.info("Cleared idempotency key: {}", idempotencyKey);
        }
    }
}