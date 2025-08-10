package com.claims.payment;

import com.claims.domain.PaymentRecord;
import com.claims.repository.PaymentRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

/**
 * 支付模拟器 - 模拟银行转账和第三方支付
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentSimulator {

    private final Random random = new Random();
    private final PaymentRecordRepository paymentRecordRepository;

    /**
     * 发起支付
     */
    public PaymentResult initiatePayment(PaymentRequest request) {
        log.info("发起支付，案件ID: {}, 金额: {}, 方式: {}", 
                request.getClaimId(), request.getAmount(), request.getMethod());
        
        // 模拟支付处理时间
        try {
            Thread.sleep(1000 + random.nextInt(2000)); // 1-3秒
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        PaymentResult result = new PaymentResult();
        result.setPaymentId(UUID.randomUUID());
        result.setClaimId(request.getClaimId());
        result.setAmount(request.getAmount());
        result.setMethod(request.getMethod());
        result.setProcessedAt(LocalDateTime.now());
        
        // 模拟支付结果（95%成功率）
        boolean success = random.nextDouble() < 0.95;
        
        if (success) {
            result.setStatus(PaymentStatus.SUCCESS);
            result.setTransferRef(generateTransferRef(request.getMethod()));
            result.setMessage("支付成功");
        } else {
            result.setStatus(PaymentStatus.FAILED);
            result.setMessage(generateFailureReason());
        }
        
        // 保存支付记录到数据库
        savePaymentRecord(result);
        
        log.info("支付处理完成，案件ID: {}, 状态: {}, 流水号: {}", 
                request.getClaimId(), result.getStatus(), result.getTransferRef());
        
        return result;
    }

    /**
     * 查询支付状态
     */
    public PaymentStatus queryPaymentStatus(UUID paymentId) {
        log.info("查询支付状态，支付ID: {}", paymentId);
        
        // 模拟查询延迟
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 模拟状态查询（大部分成功）
        double rand = random.nextDouble();
        if (rand < 0.85) {
            return PaymentStatus.SUCCESS;
        } else if (rand < 0.95) {
            return PaymentStatus.PROCESSING;
        } else {
            return PaymentStatus.FAILED;
        }
    }

    /**
     * 生成电子回单
     */
    public byte[] generateReceipt(UUID claimId, PaymentResult paymentResult) {
        log.info("生成电子回单，案件ID: {}", claimId);
        
        // 模拟PDF生成（实际应使用PDF库如iText）
        String receiptContent = String.format(
            "电子回单\n" +
            "案件号: %s\n" +
            "支付金额: %s 元\n" +
            "支付方式: %s\n" +
            "流水号: %s\n" +
            "支付时间: %s\n" +
            "状态: %s\n",
            claimId,
            paymentResult.getAmount(),
            getPaymentMethodText(paymentResult.getMethod()),
            paymentResult.getTransferRef(),
            paymentResult.getProcessedAt(),
            getPaymentStatusText(paymentResult.getStatus())
        );
        
        return receiptContent.getBytes();
    }

    private String generateTransferRef(PaymentMethod method) {
        String prefix = switch (method) {
            case BANK_TRANSFER -> "BT";
            case ALIPAY -> "AP";
            case WECHAT_PAY -> "WX";
            case CHECK -> "CK";
            case THIRD_PARTY -> "TP";
        };
        
        return prefix + System.currentTimeMillis() + String.format("%04d", random.nextInt(10000));
    }

    private String generateFailureReason() {
        String[] reasons = {
            "账户余额不足",
            "账户信息错误",
            "银行系统维护",
            "网络连接超时",
            "账户状态异常"
        };
        return reasons[random.nextInt(reasons.length)];
    }

    private String getPaymentMethodText(PaymentMethod method) {
        return switch (method) {
            case BANK_TRANSFER -> "银行转账";
            case ALIPAY -> "支付宝";
            case WECHAT_PAY -> "微信支付";
            case CHECK -> "支票";
            case THIRD_PARTY -> "第三方支付";
        };
    }

    private String getPaymentStatusText(PaymentStatus status) {
        return switch (status) {
            case PENDING -> "待处理";
            case PROCESSING -> "处理中";
            case SUCCESS -> "成功";
            case FAILED -> "失败";
        };
    }

    /**
     * 保存支付记录到数据库
     */
    private void savePaymentRecord(PaymentResult result) {
        try {
            PaymentRecord record = new PaymentRecord();
            record.setPaymentId(result.getPaymentId());
            record.setClaimId(UUID.fromString(result.getClaimId()));
            record.setAmount(result.getAmount());
            
            // 转换支付方式枚举
            record.setMethod(convertToRecordMethod(result.getMethod()));
            
            // 转换支付状态枚举
            record.setStatus(convertToRecordStatus(result.getStatus()));
            
            record.setTransferRef(result.getTransferRef());
            record.setMessage(result.getMessage());
            record.setProcessedAt(result.getProcessedAt());
            
            paymentRecordRepository.save(record);
            log.info("支付记录已保存到数据库，支付ID: {}", result.getPaymentId());
        } catch (Exception e) {
            log.error("保存支付记录失败，支付ID: {}", result.getPaymentId(), e);
        }
    }

    /**
     * 转换支付方式枚举
     */
    private PaymentRecord.PaymentMethod convertToRecordMethod(PaymentMethod method) {
        return switch (method) {
            case BANK_TRANSFER -> PaymentRecord.PaymentMethod.BANK_TRANSFER;
            case ALIPAY -> PaymentRecord.PaymentMethod.ALIPAY;
            case WECHAT_PAY -> PaymentRecord.PaymentMethod.WECHAT_PAY;
            default -> PaymentRecord.PaymentMethod.BANK_TRANSFER;
        };
    }

    /**
     * 转换支付状态枚举
     */
    private PaymentRecord.PaymentStatus convertToRecordStatus(PaymentStatus status) {
        return switch (status) {
            case SUCCESS -> PaymentRecord.PaymentStatus.SUCCESS;
            case FAILED -> PaymentRecord.PaymentStatus.FAILED;
            default -> PaymentRecord.PaymentStatus.PENDING;
        };
    }

    public enum PaymentMethod {
        BANK_TRANSFER, ALIPAY, WECHAT_PAY, CHECK, THIRD_PARTY
    }

    public enum PaymentStatus {
        PENDING, PROCESSING, SUCCESS, FAILED
    }
}