package com.claims.api.dto;

import com.claims.domain.Claim;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class ClaimDetailResponse {
    
    private UUID id;
    private String policyNo;
    private Claim.Channel channel;
    private Claim.ClaimStatus status;
    private LocalDateTime accidentAt;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private List<AttachmentDto> attachments;
    private AssessmentDto assessment;
    private ReviewDto review;
    private PayoutDto payout;
    private FraudSummaryDto fraud;
    
    @Data
    public static class AttachmentDto {
        private UUID id;
        private String type;
        private String uri;
        private Long size;
        private String hash;
    }
    
    @Data
    public static class AssessmentDto {
        private java.math.BigDecimal amount;
        private String assessor;
        private LocalDateTime ts;
        private String notes;
    }
    
    @Data
    public static class ReviewDto {
        private Boolean approved;
        private String reviewer;
        private LocalDateTime ts;
        private String notes;
    }
    
    @Data
    public static class PayoutDto {
        private java.math.BigDecimal amount;
        private String method;
        private String status;
        private String transferRef;
    }
    
    @Data
    public static class FraudSummaryDto {
        private java.math.BigDecimal score;
        private String level;
        private List<String> reasons;
    }
}