package com.claims.repository;

import com.claims.domain.NotificationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 通知历史记录数据访问层
 */
@Repository
public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, UUID> {

    /**
     * 根据通知ID查找记录
     */
    Optional<NotificationRecord> findByNotificationId(UUID notificationId);

    /**
     * 根据案件ID查找通知记录
     */
    List<NotificationRecord> findByClaimIdOrderByCreatedAtDesc(UUID claimId);

    /**
     * 根据状态查找通知记录
     */
    Page<NotificationRecord> findByStatus(NotificationRecord.NotificationStatus status, Pageable pageable);

    /**
     * 根据类型查找记录
     */
    Page<NotificationRecord> findByType(NotificationRecord.NotificationType type, Pageable pageable);

    /**
     * 根据状态和类型查找记录
     */
    Page<NotificationRecord> findByStatusAndType(
            NotificationRecord.NotificationStatus status, 
            NotificationRecord.NotificationType type, 
            Pageable pageable
    );

    /**
     * 根据收件人查找记录
     */
    Page<NotificationRecord> findByRecipientContainingIgnoreCase(String recipient, Pageable pageable);

    /**
     * 查找指定时间范围内的通知记录
     */
    @Query("SELECT n FROM NotificationRecord n WHERE n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<NotificationRecord> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 统计各状态的通知数量
     */
    @Query("SELECT n.status, COUNT(n) FROM NotificationRecord n GROUP BY n.status")
    List<Object[]> countByStatus();

    /**
     * 统计各类型的通知数量
     */
    @Query("SELECT n.type, COUNT(n) FROM NotificationRecord n GROUP BY n.type")
    List<Object[]> countByType();

    /**
     * 查找失败的通知记录
     */
    List<NotificationRecord> findByStatusAndCreatedAtAfterOrderByCreatedAtDesc(
            NotificationRecord.NotificationStatus status, 
            LocalDateTime after
    );

    /**
     * 查找最近的通知记录
     */
    List<NotificationRecord> findTop20ByOrderByCreatedAtDesc();

    /**
     * 根据模板ID查找记录
     */
    List<NotificationRecord> findByTemplateIdOrderByCreatedAtDesc(String templateId);
}