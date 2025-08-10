package com.claims.payment;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 支付结果
 */
@Data
public class PaymentResult {
    
    private UUID paymentId;
    private String claimId;
    private BigDecimal amount;
    private PaymentSimulator.PaymentMethod method;
    private PaymentSimulator.PaymentStatus status;
    private String transferRef;
    private String message;
    private LocalDateTime processedAt;
    
    public boolean isSuccess() {
        return status == PaymentSimulator.PaymentStatus.SUCCESS;
    }
    
    public boolean isFailed() {
        return status == PaymentSimulator.PaymentStatus.FAILED;
    }
    
    public boolean isProcessing() {
        return status == PaymentSimulator.PaymentStatus.PROCESSING;
    }
}