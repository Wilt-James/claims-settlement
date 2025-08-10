package com.claims.api;

import com.claims.api.dto.ClaimCreateRequest;
import com.claims.api.dto.ClaimDetailResponse;
import com.claims.api.dto.IdResponse;
import com.claims.rules.RulesResult;
import com.claims.fraud.FraudResult;
import com.claims.service.ClaimService;
import com.claims.common.RateLimit;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For development only
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    @RateLimit(key = "create-claim", maxRequests = 10, windowMinutes = 1)
    public ResponseEntity<IdResponse> createClaim(@Valid @RequestBody ClaimCreateRequest request) {
        UUID claimId = claimService.createClaim(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new IdResponse(claimId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClaimDetailResponse> getClaim(@PathVariable UUID id) {
        ClaimDetailResponse claim = claimService.getClaimDetail(id);
        return ResponseEntity.ok(claim);
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<IdResponse> uploadAttachment(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {
        
        UUID attachmentId = claimService.uploadAttachment(id, file, type);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new IdResponse(attachmentId));
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<List<Object>> getClaimEvents(@PathVariable UUID id) {
        List<Object> events = claimService.getClaimEvents(id);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClaimDetailResponse>> searchClaims(
            @RequestParam(required = false) String policyNo,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<ClaimDetailResponse> claims = claimService.searchClaims(policyNo, status, page, size);
        return ResponseEntity.ok(claims);
    }

    @GetMapping("/policy/{policyNo}")
    public ResponseEntity<List<ClaimDetailResponse>> getClaimsByPolicy(@PathVariable String policyNo) {
        List<ClaimDetailResponse> claims = claimService.getClaimsByPolicy(policyNo);
        return ResponseEntity.ok(claims);
    }

    @GetMapping
    public ResponseEntity<List<ClaimDetailResponse>> getAllClaims(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<ClaimDetailResponse> claims = claimService.getAllClaims(page, size);
        return ResponseEntity.ok(claims);
    }

    @PostMapping("/{id}/validate")
    public ResponseEntity<RulesResult> validateClaim(@PathVariable UUID id) {
        RulesResult result = claimService.validateClaimRules(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/fraud-check")
    public ResponseEntity<FraudResult> checkFraud(@PathVariable UUID id) {
        FraudResult result = claimService.evaluateClaimFraud(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/assess")
    public ResponseEntity<String> assessClaim(
            @PathVariable UUID id,
            @RequestBody AssessmentRequest request) {
        claimService.assessClaim(id, request);
        return ResponseEntity.ok("定损完成");
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<String> reviewClaim(
            @PathVariable UUID id,
            @RequestBody ReviewRequest request) {
        claimService.reviewClaim(id, request);
        return ResponseEntity.ok("审核完成");
    }

    // DTO classes for requests
    public static class AssessmentRequest {
        private java.math.BigDecimal amount;
        private String assessor;
        private String notes;

        // Getters and setters
        public java.math.BigDecimal getAmount() { return amount; }
        public void setAmount(java.math.BigDecimal amount) { this.amount = amount; }
        public String getAssessor() { return assessor; }
        public void setAssessor(String assessor) { this.assessor = assessor; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class ReviewRequest {
        private boolean approved;
        private String notes;

        // Getters and setters
        public boolean isApproved() { return approved; }
        public void setApproved(boolean approved) { this.approved = approved; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
}