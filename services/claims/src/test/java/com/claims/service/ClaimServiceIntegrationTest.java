package com.claims.service;

import com.claims.api.dto.ClaimCreateRequest;
import com.claims.domain.Claim;
import com.claims.repository.ClaimRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ClaimService 集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClaimServiceIntegrationTest {

    @Autowired
    private ClaimService claimService;

    @Autowired
    private ClaimRepository claimRepository;

    @Test
    void testCreateClaim_ShouldCreateSuccessfully() {
        // Given
        ClaimCreateRequest request = new ClaimCreateRequest();
        request.setPolicyNo("POL-2024-TEST");
        request.setDescription("测试理赔申请");
        request.setAccidentAt(LocalDateTime.now().minusDays(1));
        request.setChannel(Claim.Channel.WEB);

        // When
        UUID claimId = claimService.createClaim(request);

        // Then
        assertNotNull(claimId);
        
        Claim savedClaim = claimRepository.findById(claimId).orElse(null);
        assertNotNull(savedClaim);
        assertEquals("POL-2024-TEST", savedClaim.getPolicyNo());
        assertEquals("测试理赔申请", savedClaim.getDescription());
        assertEquals(Claim.Channel.WEB, savedClaim.getChannel());
        assertEquals(Claim.ClaimStatus.NEW, savedClaim.getStatus());
    }

    @Test
    void testCreateClaimIdempotency_ShouldReturnSameId() {
        // Given
        ClaimCreateRequest request = new ClaimCreateRequest();
        request.setPolicyNo("POL-2024-IDEM");
        request.setDescription("幂等性测试");
        request.setAccidentAt(LocalDateTime.now().minusDays(1));
        request.setChannel(Claim.Channel.CALL);

        // When - 创建两次相同的请求
        UUID claimId1 = claimService.createClaim(request);
        UUID claimId2 = claimService.createClaim(request);

        // Then - 应该返回相同的ID（幂等性）
        assertEquals(claimId1, claimId2);
        
        // 数据库中应该只有一条记录
        long count = claimRepository.findByPolicyNoOrderByCreatedAtDesc("POL-2024-IDEM").size();
        assertEquals(1, count);
    }

    @Test
    void testGetClaimDetail_ShouldReturnCorrectDetails() {
        // Given
        ClaimCreateRequest request = new ClaimCreateRequest();
        request.setPolicyNo("POL-2024-DETAIL");
        request.setDescription("详情测试");
        request.setAccidentAt(LocalDateTime.now().minusDays(2));
        request.setChannel(Claim.Channel.APP);

        UUID claimId = claimService.createClaim(request);

        // When
        var claimDetail = claimService.getClaimDetail(claimId);

        // Then
        assertNotNull(claimDetail);
        assertEquals(claimId, claimDetail.getId());
        assertEquals("POL-2024-DETAIL", claimDetail.getPolicyNo());
        assertEquals("详情测试", claimDetail.getDescription());
        assertEquals("APP", claimDetail.getChannel());
        assertEquals("NEW", claimDetail.getStatus());
        assertNotNull(claimDetail.getCreatedAt());
    }

    @Test
    void testGetClaimsByPolicy_ShouldReturnCorrectClaims() {
        // Given
        String policyNo = "POL-2024-MULTI";
        
        // 创建多个理赔申请
        for (int i = 1; i <= 3; i++) {
            ClaimCreateRequest request = new ClaimCreateRequest();
            request.setPolicyNo(policyNo);
            request.setDescription("测试申请 " + i);
            request.setAccidentAt(LocalDateTime.now().minusDays(i));
            request.setChannel(Claim.Channel.WEB);
            
            claimService.createClaim(request);
        }

        // When
        var claims = claimService.getClaimsByPolicy(policyNo);

        // Then
        assertEquals(3, claims.size());
        
        // 验证按创建时间倒序排列
        for (int i = 0; i < claims.size() - 1; i++) {
            assertTrue(claims.get(i).getCreatedAt().isAfter(claims.get(i + 1).getCreatedAt()) ||
                      claims.get(i).getCreatedAt().isEqual(claims.get(i + 1).getCreatedAt()));
        }
    }

    @Test
    void testValidateClaimRules_ShouldExecuteSuccessfully() {
        // Given
        ClaimCreateRequest request = new ClaimCreateRequest();
        request.setPolicyNo("POL-2024-RULES");
        request.setDescription("规则测试");
        request.setAccidentAt(LocalDateTime.now().minusDays(1));
        request.setChannel(Claim.Channel.WEB);

        UUID claimId = claimService.createClaim(request);

        // When
        var rulesResult = claimService.validateClaimRules(claimId);

        // Then
        assertNotNull(rulesResult);
        assertNotNull(rulesResult.getDecision());
        assertNotNull(rulesResult.getReasons());
        
        // 验证案件状态已更新
        Claim updatedClaim = claimRepository.findById(claimId).orElse(null);
        assertNotNull(updatedClaim);
        // 状态应该根据规则结果更新
        assertNotEquals(Claim.ClaimStatus.NEW, updatedClaim.getStatus());
    }

    @Test
    void testEvaluateClaimFraud_ShouldExecuteSuccessfully() {
        // Given
        ClaimCreateRequest request = new ClaimCreateRequest();
        request.setPolicyNo("POL-2024-FRAUD");
        request.setDescription("欺诈检测测试");
        request.setAccidentAt(LocalDateTime.now().minusDays(1));
        request.setChannel(Claim.Channel.WEB);

        UUID claimId = claimService.createClaim(request);

        // When
        var fraudResult = claimService.evaluateClaimFraud(claimId);

        // Then
        assertNotNull(fraudResult);
        assertNotNull(fraudResult.getLevel());
        assertNotNull(fraudResult.getScore());
        assertNotNull(fraudResult.getReasons());
        
        // 验证欺诈标记已保存
        Claim updatedClaim = claimRepository.findById(claimId).orElse(null);
        assertNotNull(updatedClaim);
        assertNotNull(updatedClaim.getFraudFlag());
        assertEquals(fraudResult.getScore(), updatedClaim.getFraudFlag().getScore());
    }
}