package com.claims.api;

import com.claims.fraud.FraudDetector;
import com.claims.fraud.FraudInput;
import com.claims.fraud.FraudResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 欺诈检测 REST 接口
 */
@RestController
@RequestMapping("/api/fraud")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FraudController {

    private final FraudDetector fraudDetector;

    @PostMapping("/evaluate")
    public ResponseEntity<FraudResult> evaluateFraud(@RequestBody FraudInput input) {
        FraudResult result = fraudDetector.evaluate(input);
        return ResponseEntity.ok(result);
    }
}