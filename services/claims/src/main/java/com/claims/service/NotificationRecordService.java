package com.claims.service;

import com.claims.domain.NotificationRecord;
import com.claims.repository.NotificationRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 通知记录服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationRecordService {

    private final NotificationRecordRepository notificationRecordRepository;

    /**
     * 分页查询通知记录
     */
    public Page<NotificationRecord> getNotificationRecords(int page, int size, String status, String type) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        if (status != null && type != null) {
            NotificationRecord.NotificationStatus notificationStatus = NotificationRecord.NotificationStatus.valueOf(status);
            NotificationRecord.NotificationType notificationType = NotificationRecord.NotificationType.valueOf(type);
            return notificationRecordRepository.findByStatusAndType(notificationStatus, notificationType, pageable);
        } else if (status != null) {
            NotificationRecord.NotificationStatus notificationStatus = NotificationRecord.NotificationStatus.valueOf(status);
            return notificationRecordRepository.findByStatus(notificationStatus, pageable);
        } else if (type != null) {
            NotificationRecord.NotificationType notificationType = NotificationRecord.NotificationType.valueOf(type);
            return notificationRecordRepository.findByType(notificationType, pageable);
        } else {
            return notificationRecordRepository.findAll(pageable);
        }
    }

    /**
     * 根据案件ID查询通知记录
     */
    public List<NotificationRecord> getNotificationRecordsByClaimId(UUID claimId) {
        return notificationRecordRepository.findByClaimIdOrderByCreatedAtDesc(claimId);
    }

    /**
     * 根据通知ID查询通知记录
     */
    public Optional<NotificationRecord> getNotificationRecordByNotificationId(UUID notificationId) {
        return notificationRecordRepository.findByNotificationId(notificationId);
    }

    /**
     * 根据收件人搜索通知记录
     */
    public Page<NotificationRecord> searchNotificationRecordsByRecipient(String recipient, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return notificationRecordRepository.findByRecipientContainingIgnoreCase(recipient, pageable);
    }

    /**
     * 获取通知统计信息
     */
    public Map<String, Object> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 各状态统计
        List<Object[]> statusCounts = notificationRecordRepository.countByStatus();
        Map<String, Long> statusStats = new HashMap<>();
        long totalNotifications = 0;
        long sentNotifications = 0;
        long pendingNotifications = 0;
        
        for (Object[] row : statusCounts) {
            NotificationRecord.NotificationStatus status = (NotificationRecord.NotificationStatus) row[0];
            Long count = (Long) row[1];
            statusStats.put(status.name(), count);
            totalNotifications += count;
            
            if (status == NotificationRecord.NotificationStatus.SENT || 
                status == NotificationRecord.NotificationStatus.DELIVERED) {
                sentNotifications += count;
            } else if (status == NotificationRecord.NotificationStatus.PENDING) {
                pendingNotifications += count;
            }
        }
        
        stats.put("totalNotifications", totalNotifications);
        stats.put("sentNotifications", sentNotifications);
        stats.put("pendingNotifications", pendingNotifications);
        stats.put("statusStats", statusStats);
        
        // 各类型统计
        List<Object[]> typeCounts = notificationRecordRepository.countByType();
        Map<String, Long> typeStats = new HashMap<>();
        for (Object[] row : typeCounts) {
            NotificationRecord.NotificationType type = (NotificationRecord.NotificationType) row[0];
            Long count = (Long) row[1];
            typeStats.put(type.name(), count);
        }
        stats.put("typeStats", typeStats);
        
        // 模板数量（简化统计）
        stats.put("totalTemplates", 5); // 固定值，实际应该从模板表查询
        
        return stats;
    }

    /**
     * 获取最近的通知记录
     */
    public List<NotificationRecord> getRecentNotificationRecords() {
        return notificationRecordRepository.findTop20ByOrderByCreatedAtDesc();
    }

    /**
     * 根据时间范围查询通知记录
     */
    public List<NotificationRecord> getNotificationRecordsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return notificationRecordRepository.findByDateRange(startDate, endDate);
    }

    /**
     * 获取失败的通知记录
     */
    public List<NotificationRecord> getFailedNotificationRecords(LocalDateTime since) {
        return notificationRecordRepository.findByStatusAndCreatedAtAfterOrderByCreatedAtDesc(
                NotificationRecord.NotificationStatus.FAILED, since);
    }

    /**
     * 根据模板ID查询通知记录
     */
    public List<NotificationRecord> getNotificationRecordsByTemplateId(String templateId) {
        return notificationRecordRepository.findByTemplateIdOrderByCreatedAtDesc(templateId);
    }
}