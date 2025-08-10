package com.claims.api;

import com.claims.domain.NotificationRecord;
import com.claims.notification.NotificationRequest;
import com.claims.notification.NotificationResult;
import com.claims.notification.NotificationSimulator;
import com.claims.service.NotificationRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 通知 REST 接口
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationSimulator notificationSimulator;
    private final NotificationRecordService notificationRecordService;

    @PostMapping("/send")
    public ResponseEntity<NotificationResult> sendNotification(@RequestBody NotificationRequest request) {
        NotificationResult result = notificationSimulator.sendNotification(request);
        return ResponseEntity.accepted().body(result);
    }

    @GetMapping
    public ResponseEntity<List<NotificationResult>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        
        // 模拟返回通知列表
        List<NotificationResult> notifications = notificationSimulator.getNotificationHistory(page, size, status, type);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationResult> getNotification(@PathVariable UUID id) {
        NotificationResult notification = notificationSimulator.getNotificationById(id);
        return ResponseEntity.ok(notification);
    }

    @PostMapping("/{id}/resend")
    public ResponseEntity<NotificationResult> resendNotification(@PathVariable UUID id) {
        NotificationResult result = notificationSimulator.resendNotification(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/templates")
    public ResponseEntity<List<Map<String, Object>>> getTemplates() {
        List<Map<String, Object>> templates = notificationSimulator.getTemplates();
        return ResponseEntity.ok(templates);
    }

    @PostMapping("/templates")
    public ResponseEntity<Map<String, Object>> createTemplate(@RequestBody Map<String, Object> template) {
        Map<String, Object> created = notificationSimulator.createTemplate(template);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/templates/{id}")
    public ResponseEntity<Map<String, Object>> updateTemplate(
            @PathVariable UUID id, 
            @RequestBody Map<String, Object> template) {
        Map<String, Object> updated = notificationSimulator.updateTemplate(id, template);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable UUID id) {
        notificationSimulator.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getNotificationStats() {
        Map<String, Object> stats = notificationSimulator.getStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * 分页查询通知记录
     */
    @GetMapping("/records")
    public ResponseEntity<Page<NotificationRecord>> getNotificationRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        Page<NotificationRecord> records = notificationRecordService.getNotificationRecords(page, size, status, type);
        return ResponseEntity.ok(records);
    }

    /**
     * 根据案件ID查询通知记录
     */
    @GetMapping("/records/claim/{claimId}")
    public ResponseEntity<List<NotificationRecord>> getNotificationRecordsByClaimId(@PathVariable UUID claimId) {
        List<NotificationRecord> records = notificationRecordService.getNotificationRecordsByClaimId(claimId);
        return ResponseEntity.ok(records);
    }

    /**
     * 根据通知ID查询通知记录
     */
    @GetMapping("/records/{notificationId}")
    public ResponseEntity<NotificationRecord> getNotificationRecordByNotificationId(@PathVariable UUID notificationId) {
        return notificationRecordService.getNotificationRecordByNotificationId(notificationId)
                .map(record -> ResponseEntity.ok(record))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 根据收件人搜索通知记录
     */
    @GetMapping("/records/search")
    public ResponseEntity<Page<NotificationRecord>> searchNotificationRecordsByRecipient(
            @RequestParam String recipient,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<NotificationRecord> records = notificationRecordService.searchNotificationRecordsByRecipient(recipient, page, size);
        return ResponseEntity.ok(records);
    }

    /**
     * 获取通知统计信息
     */
    @GetMapping("/records/statistics")
    public ResponseEntity<Map<String, Object>> getNotificationRecordStatistics() {
        Map<String, Object> stats = notificationRecordService.getNotificationStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取最近的通知记录
     */
    @GetMapping("/records/recent")
    public ResponseEntity<List<NotificationRecord>> getRecentNotificationRecords() {
        List<NotificationRecord> records = notificationRecordService.getRecentNotificationRecords();
        return ResponseEntity.ok(records);
    }
}