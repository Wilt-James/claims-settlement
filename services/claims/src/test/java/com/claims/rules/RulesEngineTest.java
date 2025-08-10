package com.claims.rules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 规则引擎单元测试
 */
@ExtendWith(MockitoExtension.class)
class RulesEngineTest {

    @InjectMocks
    private RulesEngine rulesEngine;

    private RulesInput validInput;

    @BeforeEach
    void setUp() {
        validInput = new RulesInput();
        validInput.setClaimId(UUID.randomUUID());
        validInput.setPolicyNo("POL-2024-001");
        validInput.setAccidentAt(LocalDateTime.now().minusDays(1));
        validInput.setDescription("正常的事故描述");
        validInput.setMaterials(Arrays.asList("ACCIDENT_PHOTO", "POLICE_REPORT"));
    }

    @Test
    void testValidClaim_ShouldPass() {
        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertTrue(result.isPassed());
        assertEquals(RulesEngine.RulesDecision.PASS, result.getDecision());
        assertTrue(result.getReasons().isEmpty());
    }

    @Test
    void testInvalidPolicyFormat_ShouldReject() {
        // Given
        validInput.setPolicyNo("INVALID-FORMAT");

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertFalse(result.isPassed());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("保单号格式不正确")));
    }

    @Test
    void testExpiredPolicy_ShouldReject() {
        // Given
        validInput.setPolicyNo("POL-2024-EXPIRED");

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertTrue(result.isRejected());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("保单已过期")));
    }

    @Test
    void testFutureAccidentTime_ShouldReject() {
        // Given
        validInput.setAccidentAt(LocalDateTime.now().plusDays(1));

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertFalse(result.isPassed());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("事故时间不能是未来时间")));
    }

    @Test
    void testOverdueAccident_ShouldReject() {
        // Given
        validInput.setAccidentAt(LocalDateTime.now().minusDays(35));

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertFalse(result.isPassed());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("超过30天报案时效")));
    }

    @Test
    void testMissingMaterials_ShouldNeedSupplement() {
        // Given
        validInput.setMaterials(Arrays.asList());

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertTrue(result.needsSupplement());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("缺少必要的理赔材料")));
    }

    @Test
    void testAutoInsuranceMissingPhoto_ShouldNeedSupplement() {
        // Given
        validInput.setPolicyNo("POL-2024-AUTO");
        validInput.setMaterials(Arrays.asList("POLICE_REPORT")); // 缺少照片

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertTrue(result.needsSupplement());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("车险理赔缺少事故现场照片")));
    }

    @Test
    void testHealthInsuranceMissingMedicalReport_ShouldNeedSupplement() {
        // Given
        validInput.setPolicyNo("POL-2024-HEALTH");
        validInput.setMaterials(Arrays.asList("ID_CARD"));

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertTrue(result.needsSupplement());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("医疗险理赔缺少医疗报告")));
    }

    @Test
    void testDuplicateClaim_ShouldReject() {
        // Given
        validInput.setPolicyNo("POL-2024-DUP");

        // When
        RulesResult result = rulesEngine.validate(validInput);

        // Then
        assertTrue(result.isRejected());
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("重复申请")));
    }
}