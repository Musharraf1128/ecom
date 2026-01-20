package com.razor.ecom.controller;

import com.razor.ecom.dto.PaymentWebhookRequest;
import com.razor.ecom.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/payment")
    public ResponseEntity<Map<String, String>> handlePaymentWebhook(@Valid @RequestBody PaymentWebhookRequest request) {
        log.info("POST /api/webhooks/payment - Received webhook for order: {}, status: {}", 
                request.getOrderId(), request.getStatus());
        
        paymentService.handleWebhook(request);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Webhook processed successfully");
        return ResponseEntity.ok(response);
    }
}
