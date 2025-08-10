package com.claims.fraud;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 欺诈检测结果
 */
@Data
public class FraudResult {
    
    private BigDecimal score;
    private FraudDetector.FraudLevel level;
    private List<String> reasons;
    
    public boolean isHighRisk() {
        return level == FraudDetector.FraudLevel.HIGH || 
               level == FraudDetector.FraudLevel.CONFIRMED;
    }
    
    public boolean isSuspicious() {
        return level == FraudDetector.FraudLevel.MEDIUM || isHighRisk();
    }
    
    public boolean isLowRisk() {
        return level == FraudDetector.FraudLevel.LOW || 
               level == FraudDetector.FraudLevel.NONE;
    }
}