package com.test.bajaj.controller;

import com.test.bajaj.dto.BfhlRequest;
import com.test.bajaj.dto.BfhlResponse;
import com.test.bajaj.service.BfhlService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
public class BfhlController {

    private final BfhlService service;

    @Value("${chitkara.email}")
    private String email;

    public BfhlController(BfhlService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public ResponseEntity<BfhlResponse<Void>> healthCheck() {
        return ResponseEntity.ok(BfhlResponse.<Void>builder()
                .success(true)
                .officialEmail(email)
                .build());
    }

    @PostMapping("/bfhl")
    public ResponseEntity<BfhlResponse<Object>> handleRequest(@RequestBody BfhlRequest request) {
        int keys = 0;
        if (request.getFibonacci() != null) keys++;
        if (request.getPrime() != null) keys++;
        if (request.getLcm() != null) keys++;
        if (request.getHcf() != null) keys++;
        if (request.getAi() != null) keys++;

        if (keys != 1) {
            throw new IllegalArgumentException("Request must contain exactly one valid key");
        }

        Object result = service.processRequest(request);

        return ResponseEntity.ok(BfhlResponse.<Object>builder()
                .success(true)
                .officialEmail(email)
                .data(result)
                .build());
    }
}
