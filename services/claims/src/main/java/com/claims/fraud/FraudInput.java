package com.claims.fraud;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 欺诈检测输入参数
 */
@Data
public class FraudInput {
    
    private UUID claimId;
    private String policyNo;
    private LocalDateTime accidentAt;
    private String description;
    private String channel;
    private Double estimatedAmount;
    
    // 扩展特征
    private Map<String, Object> features;
    
    // 用户行为特征
    private String userAgent;
    private String ipAddress;
    private Integer submitHour;
}