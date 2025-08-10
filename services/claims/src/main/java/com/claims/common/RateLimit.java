package com.claims.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 限流注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    
    /**
     * 限流键前缀
     */
    String key() default "";
    
    /**
     * 时间窗口内最大请求数
     */
    int maxRequests() default 100;
    
    /**
     * 时间窗口（分钟）
     */
    int windowMinutes() default 1;
    
    /**
     * 是否按用户限流
     */
    boolean perUser() default true;
    
    /**
     * 是否按IP限流
     */
    boolean perIp() default false;
}