package com.claims.rules;

import lombok.Data;

import java.util.List;

/**
 * 规则引擎输出结果
 */
@Data
public class RulesResult {
    
    private RulesEngine.RulesDecision decision;
    private List<String> reasons;
    
    public boolean isPassed() {
        return decision == RulesEngine.RulesDecision.PASS;
    }
    
    public boolean needsSupplement() {
        return decision == RulesEngine.RulesDecision.NEED_SUPPLEMENT;
    }
    
    public boolean isRejected() {
        return decision == RulesEngine.RulesDecision.REJECT;
    }
}