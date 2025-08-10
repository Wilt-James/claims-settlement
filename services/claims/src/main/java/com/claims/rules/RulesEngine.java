package com.claims.rules;

import com.claims.domain.Claim;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 规则引擎 - 保单有效性校验、事故时间合规性检查
 */
@Component
@Slf4j
public class RulesEngine {

    /**
     * 执行规则校验
     */
    public RulesResult validate(RulesInput input) {
        log.info("开始规则校验，案件ID: {}, 保单号: {}", input.getClaimId(), input.getPolicyNo());
        
        List<String> violations = new ArrayList<>();
        
        // 1. 保单有效性校验
        validatePolicy(input, violations);
        
        // 2. 事故时间合规性校验
        validateAccidentTime(input, violations);
        
        // 3. 材料完整性校验
        validateMaterials(input, violations);
        
        // 4. 重复申请检查
        validateDuplicateClaim(input, violations);
        
        RulesDecision decision = determineDecision(violations);
        
        RulesResult result = new RulesResult();
        result.setDecision(decision);
        result.setReasons(violations);
        
        log.info("规则校验完成，案件ID: {}, 决策: {}, 违规项: {}", 
                input.getClaimId(), decision, violations.size());
        
        return result;
    }

    private void validatePolicy(RulesInput input, List<String> violations) {
        String policyNo = input.getPolicyNo();
        
        // 保单号格式校验
        if (!policyNo.matches("^POL-\\d{4}-\\d{3}$")) {
            violations.add("保单号格式不正确，应为 POL-YYYY-XXX 格式");
        }
        
        // 模拟保单有效性查询（实际应查询保单系统）
        if (policyNo.contains("INVALID")) {
            violations.add("保单已失效或不存在");
        }
        
        // 保单状态检查
        if (policyNo.contains("EXPIRED")) {
            violations.add("保单已过期");
        }
        
        // 保单类型检查（车险示例）
        if (policyNo.contains("HEALTH") && input.getAccidentAt() != null) {
            violations.add("健康险不支持事故时间申报");
        }
    }

    private void validateAccidentTime(RulesInput input, List<String> violations) {
        LocalDateTime accidentAt = input.getAccidentAt();
        if (accidentAt == null) {
            // 某些险种必须填写事故时间
            if (input.getPolicyNo().contains("AUTO")) {
                violations.add("车险必须填写事故时间");
            }
            return;
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // 事故时间不能是未来时间
        if (accidentAt.isAfter(now)) {
            violations.add("事故时间不能是未来时间");
        }
        
        // 事故时间不能超过报案时效（例如：30天）
        long daysBetween = ChronoUnit.DAYS.between(accidentAt, now);
        if (daysBetween > 30) {
            violations.add("事故发生时间超过30天报案时效");
        }
        
        // 事故时间不能早于保单生效时间（模拟）
        if (accidentAt.isBefore(LocalDateTime.now().minusYears(1))) {
            violations.add("事故时间早于保单生效时间");
        }
    }

    private void validateMaterials(RulesInput input, List<String> violations) {
        List<String> materials = input.getMaterials();
        if (materials == null || materials.isEmpty()) {
            violations.add("缺少必要的理赔材料");
            return;
        }
        
        // 车险必要材料检查
        if (input.getPolicyNo().contains("AUTO")) {
            boolean hasAccidentPhoto = materials.stream()
                    .anyMatch(m -> m.contains("ACCIDENT_PHOTO"));
            if (!hasAccidentPhoto) {
                violations.add("车险理赔缺少事故现场照片");
            }
            
            boolean hasPoliceReport = materials.stream()
                    .anyMatch(m -> m.contains("POLICE_REPORT"));
            if (!hasPoliceReport && input.getDescription() != null && 
                input.getDescription().contains("重大事故")) {
                violations.add("重大事故需要提供交警报告");
            }
        }
        
        // 医疗险必要材料检查
        if (input.getPolicyNo().contains("HEALTH")) {
            boolean hasMedicalReport = materials.stream()
                    .anyMatch(m -> m.contains("MEDICAL_REPORT"));
            if (!hasMedicalReport) {
                violations.add("医疗险理赔缺少医疗报告");
            }
        }
    }

    private void validateDuplicateClaim(RulesInput input, List<String> violations) {
        // 模拟重复申请检查（实际应查询数据库）
        String policyNo = input.getPolicyNo();
        LocalDateTime accidentAt = input.getAccidentAt();
        
        if (accidentAt != null && policyNo.contains("DUP")) {
            violations.add("检测到相同保单的重复申请");
        }
    }

    private RulesDecision determineDecision(List<String> violations) {
        if (violations.isEmpty()) {
            return RulesDecision.PASS;
        }
        
        // 检查是否有严重违规（直接拒绝）
        boolean hasRejectViolation = violations.stream()
                .anyMatch(v -> v.contains("失效") || v.contains("过期") || v.contains("重复申请"));
        
        if (hasRejectViolation) {
            return RulesDecision.REJECT;
        }
        
        // 其他违规需要补充材料
        return RulesDecision.NEED_SUPPLEMENT;
    }

    public enum RulesDecision {
        PASS,           // 通过，进入下一环节
        NEED_SUPPLEMENT, // 需要补充材料
        REJECT          // 直接拒绝
    }
}