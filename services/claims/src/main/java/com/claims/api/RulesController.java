package com.claims.api;

import com.claims.rules.RulesEngine;
import com.claims.rules.RulesInput;
import com.claims.rules.RulesResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 规则引擎 REST 接口
 */
@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RulesController {

    private final RulesEngine rulesEngine;

    @PostMapping("/validate")
    public ResponseEntity<RulesResult> validateClaim(@RequestBody RulesInput input) {
        RulesResult result = rulesEngine.validate(input);
        return ResponseEntity.ok(result);
    }
}