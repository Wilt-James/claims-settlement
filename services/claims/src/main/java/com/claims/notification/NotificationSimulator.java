package com.claims.notification;

import com.claims.domain.NotificationRecord;
import com.claims.repository.NotificationRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通知模拟器 - 模拟短信和微信推送
 */
@Component
@Slf4j
public class NotificationSimulator {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final NotificationRecordRepository notificationRecordRepository;
    
    // 存储通知历史记录（保留内存缓存以提高性能）
    private final Map<UUID, NotificationResult> notificationHistory = new ConcurrentHashMap<>();
    
    // 存储通知模板
    private final Map<UUID, Map<String, Object>> templates = new ConcurrentHashMap<>();
    
    public NotificationSimulator(NotificationRecordRepository notificationRecordRepository) {
        this.notificationRecordRepository = notificationRecordRepository;
        // 初始化默认模板
        initializeDefaultTemplates();
    }

    /**
     * 发送通知
     */
    public NotificationResult sendNotification(NotificationRequest request) {
        log.info("发送通知，模板: {}, 渠道: {}, 接收人: {}", 
                request.getTemplateCode(), request.getChannel(), request.getRecipient());
        
        String content = generateContent(request);
        
        NotificationResult result = new NotificationResult();
        result.setNotificationId(UUID.randomUUID());
        result.setTemplateCode(request.getTemplateCode());
        result.setChannel(request.getChannel());
        result.setRecipient(request.getRecipient());
        result.setContent(content);
        result.setSentAt(LocalDateTime.now());
        
        // 模拟发送过程
        boolean success = simulateSending(request.getChannel());
        
        if (success) {
            result.setStatus(NotificationStatus.SENT);
            result.setMessage("发送成功");
        } else {
            result.setStatus(NotificationStatus.FAILED);
            result.setMessage("发送失败：网络异常");
        }
        
        // 输出到控制台（模拟实际发送）
        logNotification(result);
        
        // 保存到历史记录（内存缓存）
        notificationHistory.put(result.getNotificationId(), result);
        
        // 保存到数据库
        saveNotificationRecord(result, request);
        
        log.info("通知发送完成，ID: {}, 状态: {}", result.getNotificationId(), result.getStatus());
        
        return result;
    }

    private String generateContent(NotificationRequest request) {
        String template = getTemplate(request.getTemplateCode());
        String content = template;
        
        // 替换模板变量
        if (request.getVariables() != null) {
            for (Map.Entry<String, Object> entry : request.getVariables().entrySet()) {
                String placeholder = "${" + entry.getKey() + "}";
                content = content.replace(placeholder, String.valueOf(entry.getValue()));
            }
        }
        
        return content;
    }

    private String getTemplate(String templateCode) {
        return switch (templateCode) {
            case "CLAIM_CREATED" -> 
                "【理赔通知】您的索赔申请已提交成功，案件号：${claimId}，我们将在3个工作日内完成审核。";
            
            case "MATERIALS_NEEDED" -> 
                "【理赔通知】您的案件${claimId}需要补充材料：${materials}，请及时提供。";
            
            case "UNDER_REVIEW" -> 
                "【理赔通知】您的案件${claimId}已进入审核阶段，预计${estimatedDays}个工作日内完成。";
            
            case "APPROVED" -> 
                "【理赔通知】您的案件${claimId}审核通过，赔付金额：${amount}元，将在3个工作日内到账。";
            
            case "REJECTED" -> 
                "【理赔通知】很抱歉，您的案件${claimId}审核未通过，原因：${reason}。如有疑问请联系客服。";
            
            case "PAYMENT_SUCCESS" -> 
                "【理赔通知】您的案件${claimId}赔款已成功转账，金额：${amount}元，流水号：${transferRef}。";
            
            case "FRAUD_DETECTED" -> 
                "【风控通知】案件${claimId}触发风险规则，已转入人工审核，请耐心等待。";
            
            default -> 
                "【系统通知】您有一条新的理赔消息，请登录系统查看详情。";
        };
    }

    private boolean simulateSending(NotificationChannel channel) {
        try {
            // 模拟网络延迟
            Thread.sleep(500 + (int)(Math.random() * 1000));
            
            // 模拟发送成功率（短信95%，微信98%）
            double successRate = switch (channel) {
                case SMS -> 0.95;
                case WECHAT -> 0.98;
            };
            
            return Math.random() < successRate;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void logNotification(NotificationResult result) {
        String channelText = switch (result.getChannel()) {
            case SMS -> "短信";
            case WECHAT -> "微信";
        };
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("📱 " + channelText + "通知模拟");
        System.out.println("=".repeat(60));
        System.out.println("接收人: " + result.getRecipient());
        System.out.println("时间: " + result.getSentAt().format(formatter));
        System.out.println("状态: " + (result.getStatus() == NotificationStatus.SENT ? "✅ 发送成功" : "❌ 发送失败"));
        System.out.println("内容: " + result.getContent());
        System.out.println("=".repeat(60) + "\n");
    }

    /**
     * 批量发送通知
     */
    public void sendBatchNotifications(String templateCode, NotificationChannel channel, 
                                     Map<String, Object> variables, String... recipients) {
        for (String recipient : recipients) {
            NotificationRequest request = new NotificationRequest();
            request.setTemplateCode(templateCode);
            request.setChannel(channel);
            request.setRecipient(recipient);
            request.setVariables(variables);
            
            sendNotification(request);
        }
    }

    /**
     * 获取通知历史记录
     */
    public List<NotificationResult> getNotificationHistory(int page, int size, String status, String type) {
        List<NotificationResult> allNotifications = new ArrayList<>(notificationHistory.values());
        
        // 按时间倒序排列
        allNotifications.sort((a, b) -> b.getSentAt().compareTo(a.getSentAt()));
        
        // 筛选
        if (status != null && !status.isEmpty()) {
            allNotifications = allNotifications.stream()
                    .filter(n -> n.getStatus().name().equals(status))
                    .toList();
        }
        
        if (type != null && !type.isEmpty()) {
            allNotifications = allNotifications.stream()
                    .filter(n -> n.getChannel().name().equals(type))
                    .toList();
        }
        
        // 分页
        int start = page * size;
        int end = Math.min(start + size, allNotifications.size());
        
        if (start >= allNotifications.size()) {
            return new ArrayList<>();
        }
        
        return allNotifications.subList(start, end);
    }

    /**
     * 根据ID获取通知
     */
    public NotificationResult getNotificationById(UUID id) {
        NotificationResult notification = notificationHistory.get(id);
        if (notification == null) {
            throw new RuntimeException("Notification not found: " + id);
        }
        return notification;
    }

    /**
     * 重新发送通知
     */
    public NotificationResult resendNotification(UUID id) {
        NotificationResult original = getNotificationById(id);
        
        // 创建新的通知请求
        NotificationRequest request = new NotificationRequest();
        request.setTemplateCode(original.getTemplateCode());
        request.setChannel(original.getChannel());
        request.setRecipient(original.getRecipient());
        
        // 重新发送
        return sendNotification(request);
    }

    /**
     * 获取模板列表
     */
    public List<Map<String, Object>> getTemplates() {
        return new ArrayList<>(templates.values());
    }

    /**
     * 创建模板
     */
    public Map<String, Object> createTemplate(Map<String, Object> template) {
        UUID id = UUID.randomUUID();
        template.put("id", id.toString());
        template.put("updatedAt", LocalDateTime.now().toString());
        templates.put(id, template);
        return template;
    }

    /**
     * 更新模板
     */
    public Map<String, Object> updateTemplate(UUID id, Map<String, Object> template) {
        if (!templates.containsKey(id)) {
            throw new RuntimeException("Template not found: " + id);
        }
        template.put("id", id.toString());
        template.put("updatedAt", LocalDateTime.now().toString());
        templates.put(id, template);
        return template;
    }

    /**
     * 删除模板
     */
    public void deleteTemplate(UUID id) {
        if (!templates.containsKey(id)) {
            throw new RuntimeException("Template not found: " + id);
        }
        templates.remove(id);
    }

    /**
     * 获取统计信息
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalNotifications = notificationHistory.size();
        long sentNotifications = notificationHistory.values().stream()
                .filter(n -> n.getStatus() == NotificationStatus.SENT)
                .count();
        long pendingNotifications = notificationHistory.values().stream()
                .filter(n -> n.getStatus() == NotificationStatus.PENDING)
                .count();
        long totalTemplates = templates.size();
        
        stats.put("totalNotifications", totalNotifications);
        stats.put("sentNotifications", sentNotifications);
        stats.put("pendingNotifications", pendingNotifications);
        stats.put("totalTemplates", totalTemplates);
        
        return stats;
    }

    /**
     * 初始化默认模板
     */
    private void initializeDefaultTemplates() {
        // 案件审核通过模板
        Map<String, Object> template1 = new HashMap<>();
        template1.put("id", UUID.randomUUID().toString());
        template1.put("name", "案件审核通过模板");
        template1.put("type", "EMAIL");
        template1.put("subject", "理赔案件审核通过通知");
        template1.put("content", "尊敬的客户，您的理赔案件{claimId}已审核通过，理赔金额为{amount}元，将在3个工作日内到账。如有疑问请联系客服。");
        template1.put("updatedAt", LocalDateTime.now().toString());
        templates.put(UUID.fromString((String) template1.get("id")), template1);

        // 定损完成模板
        Map<String, Object> template2 = new HashMap<>();
        template2.put("id", UUID.randomUUID().toString());
        template2.put("name", "定损完成模板");
        template2.put("type", "SMS");
        template2.put("subject", "定损完成通知");
        template2.put("content", "您的案件{claimId}定损已完成，定损金额{amount}元，请及时查看。");
        template2.put("updatedAt", LocalDateTime.now().toString());
        templates.put(UUID.fromString((String) template2.get("id")), template2);

        // 案件分配模板
        Map<String, Object> template3 = new HashMap<>();
        template3.put("id", UUID.randomUUID().toString());
        template3.put("name", "案件分配模板");
        template3.put("type", "SYSTEM");
        template3.put("subject", "新案件分配通知");
        template3.put("content", "您有新的案件需要处理，案件号：{claimId}，请及时处理。");
        template3.put("updatedAt", LocalDateTime.now().toString());
        templates.put(UUID.fromString((String) template3.get("id")), template3);

        // 添加一些模拟的通知历史记录
        addSampleNotifications();
    }

    /**
     * 添加示例通知记录
     */
    private void addSampleNotifications() {
        // 示例通知1
        NotificationResult notification1 = new NotificationResult();
        notification1.setNotificationId(UUID.randomUUID());
        notification1.setTemplateCode("APPROVED");
        notification1.setChannel(NotificationChannel.SMS);
        notification1.setRecipient("user@example.com");
        notification1.setContent("您的理赔案件已审核通过，理赔金额为5000元，将在3个工作日内到账。");
        notification1.setStatus(NotificationStatus.SENT);
        notification1.setSentAt(LocalDateTime.now().minusHours(2));
        notification1.setMessage("发送成功");
        notificationHistory.put(notification1.getNotificationId(), notification1);

        // 示例通知2
        NotificationResult notification2 = new NotificationResult();
        notification2.setNotificationId(UUID.randomUUID());
        notification2.setTemplateCode("UNDER_REVIEW");
        notification2.setChannel(NotificationChannel.WECHAT);
        notification2.setRecipient("138****8888");
        notification2.setContent("您的案件定损已完成，定损金额3200元，请及时查看。");
        notification2.setStatus(NotificationStatus.SENT);
        notification2.setSentAt(LocalDateTime.now().minusHours(5));
        notification2.setMessage("发送成功");
        notificationHistory.put(notification2.getNotificationId(), notification2);

        // 示例通知3
        NotificationResult notification3 = new NotificationResult();
        notification3.setNotificationId(UUID.randomUUID());
        notification3.setTemplateCode("CLAIM_CREATED");
        notification3.setChannel(NotificationChannel.SMS);
        notification3.setRecipient("agent001");
        notification3.setContent("您有新的案件需要处理，案件号：CLAIM_20240315_001");
        notification3.setStatus(NotificationStatus.PENDING);
        notification3.setSentAt(LocalDateTime.now().minusMinutes(30));
        notification3.setMessage("等待发送");
        notificationHistory.put(notification3.getNotificationId(), notification3);
    }

    /**
     * 保存通知记录到数据库
     */
    private void saveNotificationRecord(NotificationResult result, NotificationRequest request) {
        try {
            NotificationRecord record = new NotificationRecord();
            record.setNotificationId(result.getNotificationId());
            record.setClaimId(request.getClaimId());
            record.setType(convertToRecordType(result.getChannel()));
            record.setStatus(convertToRecordStatus(result.getStatus()));
            record.setRecipient(result.getRecipient());
            record.setSubject(request.getTemplateCode()); // 使用模板代码作为主题
            record.setContent(result.getContent());
            record.setTemplateId(request.getTemplateCode());
            record.setSentAt(result.getSentAt());
            
            if (result.getStatus() == NotificationStatus.SENT) {
                record.setDeliveredAt(result.getSentAt().plusSeconds(1)); // 模拟送达时间
            } else if (result.getStatus() == NotificationStatus.FAILED) {
                record.setErrorMessage(result.getMessage());
            }
            
            notificationRecordRepository.save(record);
            log.info("通知记录已保存到数据库，通知ID: {}", result.getNotificationId());
        } catch (Exception e) {
            log.error("保存通知记录失败，通知ID: {}", result.getNotificationId(), e);
        }
    }

    /**
     * 转换通知渠道枚举
     */
    private NotificationRecord.NotificationType convertToRecordType(NotificationChannel channel) {
        return switch (channel) {
            case SMS -> NotificationRecord.NotificationType.SMS;
            case WECHAT -> NotificationRecord.NotificationType.PUSH;
        };
    }

    /**
     * 转换通知状态枚举
     */
    private NotificationRecord.NotificationStatus convertToRecordStatus(NotificationStatus status) {
        return switch (status) {
            case SENT -> NotificationRecord.NotificationStatus.SENT;
            case FAILED -> NotificationRecord.NotificationStatus.FAILED;
            case PENDING -> NotificationRecord.NotificationStatus.PENDING;
        };
    }

    public enum NotificationChannel {
        SMS, WECHAT
    }

    public enum NotificationStatus {
        PENDING, SENT, FAILED
    }
}