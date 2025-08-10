package com.claims.repository;

import com.claims.domain.PaymentRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 支付记录数据访问层
 */
@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, UUID> {

    /**
     * 根据支付ID查找记录
     */
    Optional<PaymentRecord> findByPaymentId(UUID paymentId);

    /**
     * 根据案件ID查找支付记录
     */
    List<PaymentRecord> findByClaimIdOrderByCreatedAtDesc(UUID claimId);

    /**
     * 根据状态查找支付记录
     */
    Page<PaymentRecord> findByStatus(PaymentRecord.PaymentStatus status, Pageable pageable);

    /**
     * 根据支付方式查找记录
     */
    Page<PaymentRecord> findByMethod(PaymentRecord.PaymentMethod method, Pageable pageable);

    /**
     * 根据状态和方式查找记录
     */
    Page<PaymentRecord> findByStatusAndMethod(
            PaymentRecord.PaymentStatus status, 
            PaymentRecord.PaymentMethod method, 
            Pageable pageable
    );

    /**
     * 查找指定时间范围内的支付记录
     */
    @Query("SELECT p FROM PaymentRecord p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<PaymentRecord> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 统计总支付金额
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentRecord p WHERE p.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") PaymentRecord.PaymentStatus status);

    /**
     * 统计各状态的支付数量
     */
    @Query("SELECT p.status, COUNT(p) FROM PaymentRecord p GROUP BY p.status")
    List<Object[]> countByStatus();

    /**
     * 统计各支付方式的数量
     */
    @Query("SELECT p.method, COUNT(p) FROM PaymentRecord p GROUP BY p.method")
    List<Object[]> countByMethod();

    /**
     * 查找最近的支付记录
     */
    List<PaymentRecord> findTop10ByOrderByCreatedAtDesc();
}