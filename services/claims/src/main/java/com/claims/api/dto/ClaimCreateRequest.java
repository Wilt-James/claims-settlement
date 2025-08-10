package com.claims.api.dto;

import com.claims.domain.Claim;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClaimCreateRequest {
    
    @NotBlank(message = "保单号不能为空")
    @Size(max = 64, message = "保单号长度不能超过64个字符")
    private String policyNo;
    
    @NotNull(message = "提交渠道不能为空")
    private Claim.Channel channel;
    
    private LocalDateTime accidentAt;
    
    @Size(max = 2000, message = "描述长度不能超过2000个字符")
    private String description;
}