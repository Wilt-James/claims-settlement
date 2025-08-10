package com.claims.api;

import com.claims.domain.PaymentRecord;
import com.claims.payment.PaymentRequest;
import com.claims.payment.PaymentResult;
import com.claims.payment.PaymentSimulator;
import com.claims.service.ClaimService;
import com.claims.service.PaymentRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 支付 REST 接口
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentSimulator paymentSimulator;
    private final ClaimService claimService;
    private final PaymentRecordService paymentRecordService;

    @PostMapping
    public ResponseEntity<PaymentResult> initiatePayment(@RequestBody PaymentRequest request) {
        PaymentResult result = paymentSimulator.initiatePayment(request);
        
        HttpStatus status = result.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(result);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<PaymentSimulator.PaymentStatus> getPaymentStatus(@PathVariable UUID id) {
        PaymentSimulator.PaymentStatus status = paymentSimulator.queryPaymentStatus(id);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/{claimId}/receipt")
    public ResponseEntity<byte[]> getReceipt(@PathVariable String claimId) {
        // 模拟获取支付结果（实际应从数据库查询）
        PaymentResult mockResult = new PaymentResult();
        mockResult.setClaimId(claimId);
        mockResult.setAmount(java.math.BigDecimal.valueOf(5000));
        mockResult.setMethod(PaymentSimulator.PaymentMethod.BANK_TRANSFER);
        mockResult.setStatus(PaymentSimulator.PaymentStatus.SUCCESS);
        mockResult.setTransferRef("BT" + System.currentTimeMillis());
        mockResult.setProcessedAt(java.time.LocalDateTime.now());
        
        byte[] receipt = paymentSimulator.generateReceipt(UUID.fromString(claimId), mockResult);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "receipt-" + claimId + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(receipt);
    }

    /**
     * 分页查询支付记录
     */
    @GetMapping("/records")
    public ResponseEntity<Page<PaymentRecord>> getPaymentRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String method) {
        Page<PaymentRecord> records = paymentRecordService.getPaymentRecords(page, size, status, method);
        return ResponseEntity.ok(records);
    }

    /**
     * 根据案件ID查询支付记录
     */
    @GetMapping("/records/claim/{claimId}")
    public ResponseEntity<List<PaymentRecord>> getPaymentRecordsByClaimId(@PathVariable UUID claimId) {
        List<PaymentRecord> records = paymentRecordService.getPaymentRecordsByClaimId(claimId);
        return ResponseEntity.ok(records);
    }

    /**
     * 根据支付ID查询支付记录
     */
    @GetMapping("/records/{paymentId}")
    public ResponseEntity<PaymentRecord> getPaymentRecordByPaymentId(@PathVariable UUID paymentId) {
        return paymentRecordService.getPaymentRecordByPaymentId(paymentId)
                .map(record -> ResponseEntity.ok(record))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 获取支付统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getPaymentStatistics() {
        Map<String, Object> stats = paymentRecordService.getPaymentStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取最近的支付记录
     */
    @GetMapping("/records/recent")
    public ResponseEntity<List<PaymentRecord>> getRecentPaymentRecords() {
        List<PaymentRecord> records = paymentRecordService.getRecentPaymentRecords();
        return ResponseEntity.ok(records);
    }
}