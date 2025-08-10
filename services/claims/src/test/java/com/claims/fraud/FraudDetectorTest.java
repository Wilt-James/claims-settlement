package com.claims.fraud;

import com.claims.domain.Claim;
import com.claims.repository.ClaimRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 欺诈检测单元测试
 */
@ExtendWith(MockitoExtension.class)
class FraudDetectorTest {

    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private FraudDetector fraudDetector;

    private FraudInput normalInput;

    @BeforeEach
    void setUp() {
        normalInput = new FraudInput();
        normalInput.setClaimId(UUID.randomUUID());
        normalInput.setPolicyNo("POL-2024-001");
        normalInput.setAccidentAt(LocalDateTime.now().minusDays(1));
        normalInput.setDescription("正常的事故描述，车辆在正常行驶过程中发生轻微碰撞");
        normalInput.setEstimatedAmount(5000.0);

        // Mock empty historical claims by default
        when(claimRepository.findByPolicyNoOrderByCreatedAtDesc(anyString()))
                .thenReturn(Collections.emptyList());
    }

    @Test
    void testNormalClaim_ShouldBeLowRisk() {
        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.isLowRisk());
        assertEquals(FraudDetector.FraudLevel.NONE, result.getLevel());
        assertTrue(result.getScore().compareTo(BigDecimal.valueOf(10)) < 0);
    }

    @Test
    void testHighAmountClaim_ShouldIncreaseRisk() {
        // Given
        normalInput.setEstimatedAmount(150000.0);

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getScore().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("申请金额异常偏高")));
    }

    @Test
    void testRoundAmountClaim_ShouldIncreaseRisk() {
        // Given
        normalInput.setEstimatedAmount(50000.0); // 整千数

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("申请金额为整千数")));
    }

    @Test
    void testVeryQuickReport_ShouldIncreaseRisk() {
        // Given
        normalInput.setAccidentAt(LocalDateTime.now().minusMinutes(30)); // 30分钟前

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("报案时间过于及时")));
    }

    @Test
    void testNightAccident_ShouldIncreaseRisk() {
        // Given
        LocalDateTime nightTime = LocalDateTime.now().withHour(2).withMinute(0);
        normalInput.setAccidentAt(nightTime);

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("深夜时段事故")));
    }

    @Test
    void testShortDescription_ShouldIncreaseRisk() {
        // Given
        normalInput.setDescription("撞了");

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("事故描述过于简单")));
    }

    @Test
    void testSuspiciousWords_ShouldIncreaseRisk() {
        // Given
        normalInput.setDescription("车辆完全损坏，无法修复，只能报废");

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("描述包含高风险词汇")));
    }

    @Test
    void testVeryLongDescription_ShouldIncreaseRisk() {
        // Given
        String longDescription = "这是一个非常详细的描述".repeat(50); // 超过1000字符
        normalInput.setDescription(longDescription);

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("事故描述异常详细")));
    }

    @Test
    void testFrequentClaims_ShouldIncreaseRisk() {
        // Given
        // Mock multiple recent claims
        Claim recentClaim1 = new Claim();
        recentClaim1.setCreatedAt(LocalDateTime.now().minusDays(5));
        Claim recentClaim2 = new Claim();
        recentClaim2.setCreatedAt(LocalDateTime.now().minusDays(10));
        Claim recentClaim3 = new Claim();
        recentClaim3.setCreatedAt(LocalDateTime.now().minusDays(15));
        Claim recentClaim4 = new Claim();
        recentClaim4.setCreatedAt(LocalDateTime.now().minusDays(20));

        when(claimRepository.findByPolicyNoOrderByCreatedAtDesc(normalInput.getPolicyNo()))
                .thenReturn(Arrays.asList(recentClaim1, recentClaim2, recentClaim3, recentClaim4));

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("30天内申请次数异常")));
    }

    @Test
    void testHistoricalRejections_ShouldIncreaseRisk() {
        // Given
        Claim rejectedClaim = new Claim();
        rejectedClaim.setStatus(Claim.ClaimStatus.REJECTED);
        rejectedClaim.setCreatedAt(LocalDateTime.now().minusMonths(2));

        when(claimRepository.findByPolicyNoOrderByCreatedAtDesc(normalInput.getPolicyNo()))
                .thenReturn(Arrays.asList(rejectedClaim));

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.getReasons().stream()
                .anyMatch(reason -> reason.contains("存在被拒绝的历史记录")));
    }

    @Test
    void testHighRiskCombination_ShouldBeHighRisk() {
        // Given - 组合多个风险因子
        normalInput.setEstimatedAmount(200000.0); // 高金额
        normalInput.setAccidentAt(LocalDateTime.now().minusMinutes(15)); // 快速报案
        normalInput.setDescription("完全损坏"); // 敏感词汇

        // Mock frequent claims
        Claim recentClaim1 = new Claim();
        recentClaim1.setCreatedAt(LocalDateTime.now().minusDays(5));
        Claim recentClaim2 = new Claim();
        recentClaim2.setCreatedAt(LocalDateTime.now().minusDays(10));
        Claim recentClaim3 = new Claim();
        recentClaim3.setCreatedAt(LocalDateTime.now().minusDays(15));
        Claim recentClaim4 = new Claim();
        recentClaim4.setCreatedAt(LocalDateTime.now().minusDays(20));

        when(claimRepository.findByPolicyNoOrderByCreatedAtDesc(normalInput.getPolicyNo()))
                .thenReturn(Arrays.asList(recentClaim1, recentClaim2, recentClaim3, recentClaim4));

        // When
        FraudResult result = fraudDetector.evaluate(normalInput);

        // Then
        assertTrue(result.isHighRisk());
        assertTrue(result.getScore().compareTo(BigDecimal.valueOf(50)) > 0);
        assertTrue(result.getReasons().size() >= 3);
    }
}