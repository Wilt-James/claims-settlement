package com.claims.payment;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付请求
 */
@Data
public class PaymentRequest {
    
    private String claimId;
    private BigDecimal amount;
    private PaymentSimulator.PaymentMethod method;
    
    // 银行转账信息
    private String bankAccount;
    private String bankName;
    private String accountHolder;
    
    // 第三方支付信息
    private String thirdPartyAccount;
    private String thirdPartyType; // 支付宝、微信等
    
    // 备注信息
    private String remark;
}