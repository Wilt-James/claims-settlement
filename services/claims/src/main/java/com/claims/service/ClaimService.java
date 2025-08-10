package com.claims.service;

import com.claims.api.dto.ClaimCreateRequest;
import com.claims.api.dto.ClaimDetailResponse;
import com.claims.domain.*;
import com.claims.repository.ClaimEventRepository;
import com.claims.repository.ClaimRepository;
import com.claims.rules.RulesEngine;
import com.claims.rules.RulesInput;
import com.claims.rules.RulesResult;
import com.claims.fraud.FraudDetector;
import com.claims.fraud.FraudInput;
import com.claims.fraud.FraudResult;
import com.claims.common.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimEventRepository claimEventRepository;
    private final RulesEngine rulesEngine;
    private final FraudDetector fraudDetector;
    private final IdempotencyService idempotencyService;
    
    @Value("${app.file-storage.base-path:./uploads}")
    private String fileStorageBasePath;

    @Transactional
    public UUID createClaim(ClaimCreateRequest request) {
        // 使用幂等性防止重复创建
        String idempotencyKey = idempotencyService.generateKey(
            "create-claim", 
            request.getPolicyNo(), 
            String.valueOf(request.hashCode())
        );
        
        return idempotencyService.executeIdempotent(idempotencyKey, () -> {
            Claim claim = new Claim();
            claim.setPolicyNo(request.getPolicyNo());
            claim.setChannel(request.getChannel());
            claim.setAccidentAt(request.getAccidentAt());
            claim.setDescription(request.getDescription());
            claim.setStatus(Claim.ClaimStatus.NEW);
            
            claim = claimRepository.save(claim);
            
            // Create initial event
            createEvent(claim, "CLAIM_CREATED", Map.of(
                "channel", request.getChannel().name(),
                "policyNo", request.getPolicyNo()
            ), "SYSTEM");
            
            log.info("Created claim {} for policy {}", claim.getId(), claim.getPolicyNo());
            return claim.getId();
        });
    }

    @Transactional(readOnly = true)
    public ClaimDetailResponse getClaimDetail(UUID id) {
        Claim claim = claimRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + id));
        
        ClaimDetailResponse response = new ClaimDetailResponse();
        response.setId(claim.getId());
        response.setPolicyNo(claim.getPolicyNo());
        response.setChannel(claim.getChannel());
        response.setStatus(claim.getStatus());
        response.setAccidentAt(claim.getAccidentAt());
        response.setDescription(claim.getDescription());
        response.setCreatedAt(claim.getCreatedAt());
        response.setUpdatedAt(claim.getUpdatedAt());
        
        // Map attachments
        if (claim.getAttachments() != null) {
            response.setAttachments(claim.getAttachments().stream()
                    .map(this::mapAttachment)
                    .collect(Collectors.toList()));
        }
        
        // Map assessment
        if (claim.getAssessment() != null) {
            ClaimDetailResponse.AssessmentDto assessmentDto = new ClaimDetailResponse.AssessmentDto();
            assessmentDto.setAmount(claim.getAssessment().getAmount());
            assessmentDto.setAssessor(claim.getAssessment().getAssessor());
            assessmentDto.setTs(claim.getAssessment().getTs());
            assessmentDto.setNotes(claim.getAssessment().getNotes());
            response.setAssessment(assessmentDto);
        }
        
        // Map review
        if (claim.getReview() != null) {
            ClaimDetailResponse.ReviewDto reviewDto = new ClaimDetailResponse.ReviewDto();
            reviewDto.setApproved(claim.getReview().getApproved());
            reviewDto.setReviewer(claim.getReview().getReviewer());
            reviewDto.setTs(claim.getReview().getTs());
            reviewDto.setNotes(claim.getReview().getNotes());
            response.setReview(reviewDto);
        }
        
        return response;
    }

    @Transactional
    public UUID uploadAttachment(UUID claimId, MultipartFile file, String type) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
        
        if (file.getSize() > 50 * 1024 * 1024) { // 50MB
            throw new RuntimeException("File size exceeds 50MB limit");
        }
        
        try {
            // Ensure upload directory exists
            Path uploadDir = Paths.get(fileStorageBasePath);
            Files.createDirectories(uploadDir);
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String filename = UUID.randomUUID() + extension;
            Path filePath = uploadDir.resolve(filename);
            
            // Save file
            Files.copy(file.getInputStream(), filePath);
            
            // Create attachment record
            ClaimAttachment attachment = new ClaimAttachment();
            attachment.setClaim(claim);
            attachment.setType(type);
            attachment.setUri(filePath.toString());
            attachment.setSize(file.getSize());
            attachment.setHash(calculateHash(file.getBytes()));
            
            claim.getAttachments().add(attachment);
            claimRepository.save(claim);
            
            // Create event
            createEvent(claim, "ATTACHMENT_UPLOADED", Map.of(
                "type", type,
                "filename", originalFilename,
                "size", file.getSize()
            ), "USER");
            
            log.info("Uploaded attachment {} for claim {}", filename, claimId);
            return attachment.getId();
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Transactional(readOnly = true)
    public List<Object> getClaimEvents(UUID claimId) {
        List<ClaimEvent> events = claimEventRepository.findByClaimIdOrderByTsDesc(claimId);
        return events.stream()
                .map(this::mapEvent)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClaimDetailResponse> searchClaims(String policyNo, String status, int page, int size) {
        List<Claim> claims;
        
        if (policyNo != null && !policyNo.trim().isEmpty()) {
            claims = claimRepository.findByPolicyNoOrderByCreatedAtDesc(policyNo.trim());
        } else if (status != null && !status.trim().isEmpty()) {
            try {
                Claim.ClaimStatus claimStatus = Claim.ClaimStatus.valueOf(status.toUpperCase());
                claims = claimRepository.findByStatusOrderByCreatedAtDesc(claimStatus);
            } catch (IllegalArgumentException e) {
                claims = new ArrayList<>();
            }
        } else {
            // 如果没有条件，返回最近的案件
            claims = claimRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .limit(size)
                    .collect(Collectors.toList());
        }
        
        return claims.stream()
                .map(this::mapToDetailResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClaimDetailResponse> getClaimsByPolicy(String policyNo) {
        List<Claim> claims = claimRepository.findByPolicyNoOrderByCreatedAtDesc(policyNo);
        return claims.stream()
                .map(this::mapToDetailResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClaimDetailResponse> getAllClaims(int page, int size) {
        List<Claim> claims = claimRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .skip((long) page * size)
                .limit(size)
                .collect(Collectors.toList());
        
        return claims.stream()
                .map(this::mapToDetailResponse)
                .collect(Collectors.toList());
    }

    private void createEvent(Claim claim, String eventType, Map<String, Object> payload, String operator) {
        ClaimEvent event = new ClaimEvent();
        event.setClaim(claim);
        event.setEventType(eventType);
        event.setPayload(payload);
        event.setOperator(operator);
        claimEventRepository.save(event);
    }

    private ClaimDetailResponse.AttachmentDto mapAttachment(ClaimAttachment attachment) {
        ClaimDetailResponse.AttachmentDto dto = new ClaimDetailResponse.AttachmentDto();
        dto.setId(attachment.getId());
        dto.setType(attachment.getType());
        dto.setUri(attachment.getUri());
        dto.setSize(attachment.getSize());
        dto.setHash(attachment.getHash());
        return dto;
    }

    private Object mapEvent(ClaimEvent event) {
        Map<String, Object> eventMap = new HashMap<>();
        eventMap.put("id", event.getId());
        eventMap.put("eventType", event.getEventType());
        eventMap.put("payload", event.getPayload());
        eventMap.put("operator", event.getOperator());
        eventMap.put("ts", event.getTs());
        return eventMap;
    }

    private String calculateHash(byte[] bytes) {
        // Simple hash for demo - in production use SHA-256
        return String.valueOf(Arrays.hashCode(bytes));
    }

    private ClaimDetailResponse mapToDetailResponse(Claim claim) {
        ClaimDetailResponse response = new ClaimDetailResponse();
        response.setId(claim.getId());
        response.setPolicyNo(claim.getPolicyNo());
        response.setChannel(claim.getChannel());
        response.setStatus(claim.getStatus());
        response.setAccidentAt(claim.getAccidentAt());
        response.setDescription(claim.getDescription());
        response.setCreatedAt(claim.getCreatedAt());
        response.setUpdatedAt(claim.getUpdatedAt());
        
        // Map attachments (lazy loading safe)
        if (claim.getAttachments() != null && !claim.getAttachments().isEmpty()) {
            response.setAttachments(claim.getAttachments().stream()
                    .map(this::mapAttachment)
                    .collect(Collectors.toList()));
        }
        
        // Map assessment (lazy loading safe)
        if (claim.getAssessment() != null) {
            ClaimDetailResponse.AssessmentDto assessmentDto = new ClaimDetailResponse.AssessmentDto();
            assessmentDto.setAmount(claim.getAssessment().getAmount());
            assessmentDto.setAssessor(claim.getAssessment().getAssessor());
            assessmentDto.setTs(claim.getAssessment().getTs());
            assessmentDto.setNotes(claim.getAssessment().getNotes());
            response.setAssessment(assessmentDto);
        }
        
        // Map review (lazy loading safe)
        if (claim.getReview() != null) {
            ClaimDetailResponse.ReviewDto reviewDto = new ClaimDetailResponse.ReviewDto();
            reviewDto.setApproved(claim.getReview().getApproved());
            reviewDto.setReviewer(claim.getReview().getReviewer());
            reviewDto.setTs(claim.getReview().getTs());
            reviewDto.setNotes(claim.getReview().getNotes());
            response.setReview(reviewDto);
        }
        
        return response;
    }

    @Transactional
    public RulesResult validateClaimRules(UUID claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
        
        RulesInput input = new RulesInput();
        input.setClaimId(claimId);
        input.setPolicyNo(claim.getPolicyNo());
        input.setAccidentAt(claim.getAccidentAt());
        input.setDescription(claim.getDescription());
        input.setChannel(claim.getChannel().name());
        
        // 获取已上传的材料类型
        List<String> materials = claim.getAttachments().stream()
                .map(ClaimAttachment::getType)
                .collect(Collectors.toList());
        input.setMaterials(materials);
        
        RulesResult result = rulesEngine.validate(input);
        
        // 根据规则结果更新案件状态
        updateClaimStatusByRules(claim, result);
        
        // 记录规则校验事件
        createEvent(claim, "RULES_VALIDATION", Map.of(
            "decision", result.getDecision().name(),
            "reasons", result.getReasons()
        ), "SYSTEM");
        
        log.info("规则校验完成，案件ID: {}, 决策: {}", claimId, result.getDecision());
        return result;
    }

    private void updateClaimStatusByRules(Claim claim, RulesResult result) {
        switch (result.getDecision()) {
            case PASS:
                claim.setStatus(Claim.ClaimStatus.UNDER_MANUAL_REVIEW);
                break;
            case NEED_SUPPLEMENT:
                claim.setStatus(Claim.ClaimStatus.MATERIALS_PENDING);
                break;
            case REJECT:
                claim.setStatus(Claim.ClaimStatus.REJECTED);
                break;
        }
        claimRepository.save(claim);
    }

    @Transactional
    public FraudResult evaluateClaimFraud(UUID claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
        
        FraudInput input = new FraudInput();
        input.setClaimId(claimId);
        input.setPolicyNo(claim.getPolicyNo());
        input.setAccidentAt(claim.getAccidentAt());
        input.setDescription(claim.getDescription());
        input.setChannel(claim.getChannel().name());
        
        // 模拟估损金额（实际应从定损系统获取）
        if (claim.getAssessment() != null) {
            input.setEstimatedAmount(claim.getAssessment().getAmount().doubleValue());
        }
        
        FraudResult result = fraudDetector.evaluate(input);
        
        // 保存欺诈检测结果
        saveFraudFlag(claim, result);
        
        // 根据欺诈检测结果更新案件状态
        updateClaimStatusByFraud(claim, result);
        
        // 记录欺诈检测事件
        createEvent(claim, "FRAUD_EVALUATION", Map.of(
            "score", result.getScore(),
            "level", result.getLevel().name(),
            "reasons", result.getReasons()
        ), "SYSTEM");
        
        log.info("欺诈检测完成，案件ID: {}, 评分: {}, 等级: {}", 
                claimId, result.getScore(), result.getLevel());
        
        return result;
    }

    private void saveFraudFlag(Claim claim, FraudResult result) {
        FraudFlag fraudFlag = new FraudFlag();
        fraudFlag.setClaim(claim);
        fraudFlag.setScore(result.getScore());
        fraudFlag.setLevel(mapFraudLevel(result.getLevel()));
        fraudFlag.setReason(String.join("; ", result.getReasons()));
        
        claim.setFraudFlag(fraudFlag);
        claimRepository.save(claim);
    }

    private FraudFlag.FraudLevel mapFraudLevel(FraudDetector.FraudLevel detectorLevel) {
        return switch (detectorLevel) {
            case NONE -> FraudFlag.FraudLevel.NONE;
            case LOW -> FraudFlag.FraudLevel.LOW;
            case MEDIUM -> FraudFlag.FraudLevel.MEDIUM;
            case HIGH -> FraudFlag.FraudLevel.HIGH;
            case CONFIRMED -> FraudFlag.FraudLevel.CONFIRMED;
        };
    }

    private void updateClaimStatusByFraud(Claim claim, FraudResult result) {
        if (result.getLevel() == FraudDetector.FraudLevel.CONFIRMED) {
            claim.setStatus(Claim.ClaimStatus.REJECTED);
        } else if (result.isHighRisk()) {
            claim.setStatus(Claim.ClaimStatus.FRAUD_REVIEW);
        }
        // 低风险和中风险继续正常流程
        claimRepository.save(claim);
    }

    @Transactional
    public void assessClaim(UUID claimId, com.claims.api.ClaimController.AssessmentRequest request) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
        
        // 创建或更新定损记录
        Assessment assessment = claim.getAssessment();
        if (assessment == null) {
            assessment = new Assessment();
            assessment.setClaim(claim);
        }
        
        assessment.setAmount(request.getAmount());
        assessment.setAssessor(request.getAssessor());
        assessment.setNotes(request.getNotes());
        
        claim.setAssessment(assessment);
        claim.setStatus(Claim.ClaimStatus.ASSESSED);
        
        claimRepository.save(claim);
        
        // 记录定损事件
        createEvent(claim, "CLAIM_ASSESSED", Map.of(
            "amount", request.getAmount().toString(),
            "assessor", request.getAssessor(),
            "notes", request.getNotes() != null ? request.getNotes() : ""
        ), request.getAssessor());
        
        log.info("案件定损完成，案件ID: {}, 金额: {}, 定损师: {}", 
                claimId, request.getAmount(), request.getAssessor());
    }

    @Transactional
    public void reviewClaim(UUID claimId, com.claims.api.ClaimController.ReviewRequest request) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
        
        // 创建或更新审核记录
        Review review = claim.getReview();
        if (review == null) {
            review = new Review();
            review.setClaim(claim);
        }
        
        review.setApproved(request.isApproved());
        review.setReviewer("REVIEWER"); // 实际应该从认证信息获取
        review.setNotes(request.getNotes());
        
        claim.setReview(review);
        
        // 更新案件状态
        if (request.isApproved()) {
            claim.setStatus(Claim.ClaimStatus.APPROVED);
        } else {
            claim.setStatus(Claim.ClaimStatus.REJECTED);
        }
        
        claimRepository.save(claim);
        
        // 记录审核事件
        createEvent(claim, "CLAIM_REVIEWED", Map.of(
            "approved", request.isApproved(),
            "notes", request.getNotes() != null ? request.getNotes() : "",
            "decision", request.isApproved() ? "APPROVED" : "REJECTED"
        ), "REVIEWER");
        
        log.info("案件审核完成，案件ID: {}, 结果: {}", 
                claimId, request.isApproved() ? "批准" : "拒绝");
    }
}