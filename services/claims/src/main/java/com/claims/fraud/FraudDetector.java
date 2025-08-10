package com.claims.fraud;

import com.claims.domain.Claim;
import com.claims.repository.ClaimRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 欺诈检测引擎 - 基于历史数据比对和风险评分
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FraudDetector {

    private final ClaimRepository claimRepository;

    /**
     * 评估案件欺诈风险
     */
    public FraudResult evaluate(FraudInput input) {
        log.info("开始欺诈检测，案件ID: {}, 保单号: {}", input.getClaimId(), input.getPolicyNo());
        
        List<String> riskFactors = new ArrayList<>();
        BigDecimal totalScore = BigDecimal.ZERO;
        
        // 1. 频次异常检测
        totalScore = totalScore.add(checkFrequencyAnomaly(input, riskFactors));
        
        // 2. 金额异常检测
        totalScore = totalScore.add(checkAmountAnomaly(input, riskFactors));
        
        // 3. 时间模式检测
        totalScore = totalScore.add(checkTimePattern(input, riskFactors));
        
        // 4. 行为模式检测
        totalScore = totalScore.add(checkBehaviorPattern(input, riskFactors));
        
        // 5. 历史记录检测
        totalScore = totalScore.add(checkHistoricalPattern(input, riskFactors));
        
        FraudLevel level = determineFraudLevel(totalScore);
        
        FraudResult result = new FraudResult();
        result.setScore(totalScore);
        result.setLevel(level);
        result.setReasons(riskFactors);
        
        log.info("欺诈检测完成，案件ID: {}, 评分: {}, 等级: {}, 风险因子: {}", 
                input.getClaimId(), totalScore, level, riskFactors.size());
        
        return result;
    }

    private BigDecimal checkFrequencyAnomaly(FraudInput input, List<String> riskFactors) {
        String policyNo = input.getPolicyNo();
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        
        // 查询30天内同一保单的申请次数
        List<Claim> recentClaims = claimRepository.findByPolicyNoOrderByCreatedAtDesc(policyNo)
                .stream()
                .filter(claim -> claim.getCreatedAt().isAfter(thirtyDaysAgo))
                .toList();
        
        BigDecimal score = BigDecimal.ZERO;
        
        if (recentClaims.size() > 3) {
            riskFactors.add("30天内申请次数异常（" + recentClaims.size() + "次）");
            score = score.add(BigDecimal.valueOf(25));
        } else if (recentClaims.size() > 1) {
            riskFactors.add("30天内多次申请（" + recentClaims.size() + "次）");
            score = score.add(BigDecimal.valueOf(10));
        }
        
        return score;
    }

    private BigDecimal checkAmountAnomaly(FraudInput input, List<String> riskFactors) {
        BigDecimal score = BigDecimal.ZERO;
        Double estimatedAmount = input.getEstimatedAmount();
        
        if (estimatedAmount != null) {
            // 金额异常检测
            if (estimatedAmount > 100000) {
                riskFactors.add("申请金额异常偏高（" + estimatedAmount + "元）");
                score = score.add(BigDecimal.valueOf(20));
            } else if (estimatedAmount > 50000) {
                riskFactors.add("申请金额较高（" + estimatedAmount + "元）");
                score = score.add(BigDecimal.valueOf(10));
            }
            
            // 整数金额可疑
            if (estimatedAmount % 1000 == 0 && estimatedAmount > 10000) {
                riskFactors.add("申请金额为整千数，存在虚报嫌疑");
                score = score.add(BigDecimal.valueOf(5));
            }
        }
        
        return score;
    }

    private BigDecimal checkTimePattern(FraudInput input, List<String> riskFactors) {
        BigDecimal score = BigDecimal.ZERO;
        LocalDateTime accidentAt = input.getAccidentAt();
        
        if (accidentAt != null) {
            LocalDateTime now = LocalDateTime.now();
            long hoursBetween = ChronoUnit.HOURS.between(accidentAt, now);
            
            // 报案时间过于及时（可能预谋）
            if (hoursBetween < 1) {
                riskFactors.add("报案时间过于及时，存在预谋嫌疑");
                score = score.add(BigDecimal.valueOf(15));
            }
            
            // 深夜时段事故（统计上风险较高）
            int hour = accidentAt.getHour();
            if (hour >= 23 || hour <= 5) {
                riskFactors.add("深夜时段事故，风险相对较高");
                score = score.add(BigDecimal.valueOf(5));
            }
            
            // 节假日事故（需要特别关注）
            if (isHoliday(accidentAt)) {
                riskFactors.add("节假日期间事故，需要特别关注");
                score = score.add(BigDecimal.valueOf(3));
            }
        }
        
        return score;
    }

    private BigDecimal checkBehaviorPattern(FraudInput input, List<String> riskFactors) {
        BigDecimal score = BigDecimal.ZERO;
        String description = input.getDescription();
        
        if (description != null) {
            String desc = description.toLowerCase();
            
            // 描述过于简单
            if (desc.length() < 10) {
                riskFactors.add("事故描述过于简单");
                score = score.add(BigDecimal.valueOf(5));
            }
            
            // 包含敏感词汇
            String[] suspiciousWords = {"完全损坏", "无法修复", "全损", "报废"};
            for (String word : suspiciousWords) {
                if (desc.contains(word)) {
                    riskFactors.add("描述包含高风险词汇：" + word);
                    score = score.add(BigDecimal.valueOf(8));
                    break;
                }
            }
            
            // 描述过于详细（可能编造）
            if (desc.length() > 1000) {
                riskFactors.add("事故描述异常详细，可能存在编造");
                score = score.add(BigDecimal.valueOf(10));
            }
        }
        
        return score;
    }

    private BigDecimal checkHistoricalPattern(FraudInput input, List<String> riskFactors) {
        BigDecimal score = BigDecimal.ZERO;
        String policyNo = input.getPolicyNo();
        
        // 查询历史理赔记录
        List<Claim> historicalClaims = claimRepository.findByPolicyNoOrderByCreatedAtDesc(policyNo);
        
        if (historicalClaims.size() > 5) {
            riskFactors.add("历史理赔次数过多（" + historicalClaims.size() + "次）");
            score = score.add(BigDecimal.valueOf(20));
        }
        
        // 检查是否有被拒绝的历史记录
        long rejectedCount = historicalClaims.stream()
                .filter(claim -> claim.getStatus() == Claim.ClaimStatus.REJECTED)
                .count();
        
        if (rejectedCount > 0) {
            riskFactors.add("存在被拒绝的历史记录（" + rejectedCount + "次）");
            score = score.add(BigDecimal.valueOf(15));
        }
        
        return score;
    }

    private FraudLevel determineFraudLevel(BigDecimal score) {
        if (score.compareTo(BigDecimal.valueOf(70)) >= 0) {
            return FraudLevel.CONFIRMED;
        } else if (score.compareTo(BigDecimal.valueOf(50)) >= 0) {
            return FraudLevel.HIGH;
        } else if (score.compareTo(BigDecimal.valueOf(30)) >= 0) {
            return FraudLevel.MEDIUM;
        } else if (score.compareTo(BigDecimal.valueOf(10)) >= 0) {
            return FraudLevel.LOW;
        } else {
            return FraudLevel.NONE;
        }
    }

    private boolean isHoliday(LocalDateTime dateTime) {
        // 简化的节假日判断（实际应接入节假日API）
        int dayOfYear = dateTime.getDayOfYear();
        // 模拟春节、国庆等节假日
        return dayOfYear >= 1 && dayOfYear <= 7 || // 春节
               dayOfYear >= 274 && dayOfYear <= 280; // 国庆
    }

    public enum FraudLevel {
        NONE,      // 无风险
        LOW,       // 低风险
        MEDIUM,    // 中风险
        HIGH,      // 高风险
        CONFIRMED  // 确认欺诈
    }
}