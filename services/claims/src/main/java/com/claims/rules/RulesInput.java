package com.claims.rules;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 规则引擎输入参数
 */
@Data
public class RulesInput {
    
    private UUID claimId;
    private String policyNo;
    private LocalDateTime accidentAt;
    private String description;
    private List<String> materials;
    
    // 扩展字段
    private String channel;
    private Double estimatedAmount;
    private String riskLevel;
}