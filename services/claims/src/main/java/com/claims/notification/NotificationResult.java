package com.claims.notification;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 通知结果
 */
@Data
public class NotificationResult {
    
    private UUID notificationId;
    private String templateCode;
    private NotificationSimulator.NotificationChannel channel;
    private String recipient;
    private String content;
    private NotificationSimulator.NotificationStatus status;
    private String message;
    private LocalDateTime sentAt;
    
    public boolean isSuccess() {
        return status == NotificationSimulator.NotificationStatus.SENT;
    }
}