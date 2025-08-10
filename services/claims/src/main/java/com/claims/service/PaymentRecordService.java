package com.claims.service;

import com.claims.domain.PaymentRecord;
import com.claims.repository.PaymentRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 支付记录服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentRecordService {

    private final PaymentRecordRepository paymentRecordRepository;

    /**
     * 分页查询支付记录
     */
    public Page<PaymentRecord> getPaymentRecords(int page, int size, String status, String method) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        if (status != null && method != null) {
            PaymentRecord.PaymentStatus paymentStatus = PaymentRecord.PaymentStatus.valueOf(status);
            PaymentRecord.PaymentMethod paymentMethod = PaymentRecord.PaymentMethod.valueOf(method);
            return paymentRecordRepository.findByStatusAndMethod(paymentStatus, paymentMethod, pageable);
        } else if (status != null) {
            PaymentRecord.PaymentStatus paymentStatus = PaymentRecord.PaymentStatus.valueOf(status);
            return paymentRecordRepository.findByStatus(paymentStatus, pageable);
        } else if (method != null) {
            PaymentRecord.PaymentMethod paymentMethod = PaymentRecord.PaymentMethod.valueOf(method);
            return paymentRecordRepository.findByMethod(paymentMethod, pageable);
        } else {
            return paymentRecordRepository.findAll(pageable);
        }
    }

    /**
     * 根据案件ID查询支付记录
     */
    public List<PaymentRecord> getPaymentRecordsByClaimId(UUID claimId) {
        return paymentRecordRepository.findByClaimIdOrderByCreatedAtDesc(claimId);
    }

    /**
     * 根据支付ID查询支付记录
     */
    public Optional<PaymentRecord> getPaymentRecordByPaymentId(UUID paymentId) {
        return paymentRecordRepository.findByPaymentId(paymentId);
    }

    /**
     * 获取支付统计信息
     */
    public Map<String, Object> getPaymentStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总支付金额
        BigDecimal totalAmount = paymentRecordRepository.sumAmountByStatus(PaymentRecord.PaymentStatus.SUCCESS);
        stats.put("totalAmount", totalAmount);
        
        // 各状态统计
        List<Object[]> statusCounts = paymentRecordRepository.countByStatus();
        Map<String, Long> statusStats = new HashMap<>();
        long totalPayments = 0;
        long successPayments = 0;
        long pendingPayments = 0;
        
        for (Object[] row : statusCounts) {
            PaymentRecord.PaymentStatus status = (PaymentRecord.PaymentStatus) row[0];
            Long count = (Long) row[1];
            statusStats.put(status.name(), count);
            totalPayments += count;
            
            if (status == PaymentRecord.PaymentStatus.SUCCESS) {
                successPayments = count;
            } else if (status == PaymentRecord.PaymentStatus.PENDING) {
                pendingPayments = count;
            }
        }
        
        stats.put("totalPayments", totalPayments);
        stats.put("successPayments", successPayments);
        stats.put("pendingPayments", pendingPayments);
        stats.put("statusStats", statusStats);
        
        // 各支付方式统计
        List<Object[]> methodCounts = paymentRecordRepository.countByMethod();
        Map<String, Long> methodStats = new HashMap<>();
        for (Object[] row : methodCounts) {
            PaymentRecord.PaymentMethod method = (PaymentRecord.PaymentMethod) row[0];
            Long count = (Long) row[1];
            methodStats.put(method.name(), count);
        }
        stats.put("methodStats", methodStats);
        
        return stats;
    }

    /**
     * 获取最近的支付记录
     */
    public List<PaymentRecord> getRecentPaymentRecords() {
        return paymentRecordRepository.findTop10ByOrderByCreatedAtDesc();
    }

    /**
     * 根据时间范围查询支付记录
     */
    public List<PaymentRecord> getPaymentRecordsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return paymentRecordRepository.findByDateRange(startDate, endDate);
    }
}