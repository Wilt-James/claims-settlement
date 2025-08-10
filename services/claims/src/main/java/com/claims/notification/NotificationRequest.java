package com.claims.notification;

import lombok.Data;

import java.util.Map;
import java.util.UUID;

/**
 * 通知请求
 */
@Data
public class NotificationRequest {
    
    private UUID claimId;
    private String templateCode;
    private NotificationSimulator.NotificationChannel channel;
    private String recipient;
    private Map<String, Object> variables;
}