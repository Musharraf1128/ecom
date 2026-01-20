package com.razor.ecom.service;

import com.razor.ecom.dto.PaymentRequest;
import com.razor.ecom.dto.PaymentWebhookRequest;
import com.razor.ecom.model.Order;
import com.razor.ecom.model.Payment;
import com.razor.ecom.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final RestTemplate restTemplate;
    
    @Value("${payment.service.url:http://localhost:8081}")
    private String paymentServiceUrl;
    
    @Transactional
    public Payment createPayment(PaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderId());
        
        // Validate order exists and is in CREATED status
        Order order = orderService.getOrderById(request.getOrderId());
        if (order.getStatus() != Order.OrderStatus.CREATED) {
            throw new RuntimeException("Order is not in CREATED status. Current status: " + order.getStatus());
        }
        
        // Check if payment already exists for this order
        Payment existingPayment = paymentRepository.findByOrderId(request.getOrderId()).orElse(null);
        if (existingPayment != null) {
            throw new RuntimeException("Payment already exists for this order");
        }
        
        // Create payment record
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus(Payment.PaymentStatus.PENDING);
        Payment savedPayment = paymentRepository.save(payment);
        log.info("Created payment: {} with status PENDING", savedPayment.getId());
        
        // Call mock payment service (async simulation)
        try {
            Map<String, Object> paymentServiceRequest = new HashMap<>();
            paymentServiceRequest.put("paymentId", savedPayment.getId());
            paymentServiceRequest.put("orderId", request.getOrderId());
            paymentServiceRequest.put("amount", request.getAmount());
            paymentServiceRequest.put("webhookUrl", "http://localhost:8080/api/webhooks/payment");
            
            log.info("Calling payment service at: {}/payments/process", paymentServiceUrl);
            restTemplate.postForObject(paymentServiceUrl + "/payments/process", paymentServiceRequest, String.class);
            
            // Update payment gateway ID
            savedPayment.setPaymentGatewayId("mock_" + savedPayment.getId());
            paymentRepository.save(savedPayment);
        } catch (Exception e) {
            log.warn("Failed to call payment service (this is expected if mock service is not running): {}", e.getMessage());
            log.info("Payment created but mock service call failed. You'll need to manually trigger the webhook or start the mock payment service.");
        }
        
        return savedPayment;
    }
    
    @Transactional
    public void handleWebhook(PaymentWebhookRequest webhookRequest) {
        log.info("Processing payment webhook for order: {}, status: {}", 
                webhookRequest.getOrderId(), webhookRequest.getStatus());
        
        // Find payment
        Payment payment = paymentRepository.findByOrderId(webhookRequest.getOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + webhookRequest.getOrderId()));
        
        // Update payment status
        if ("SUCCESS".equalsIgnoreCase(webhookRequest.getStatus())) {
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            paymentRepository.save(payment);
            log.info("Payment {} marked as SUCCESS", payment.getId());
            
            // Update order status to PAID
            orderService.updateOrderStatus(webhookRequest.getOrderId(), Order.OrderStatus.PAID);
            log.info("Order {} marked as PAID", webhookRequest.getOrderId());
        } else if ("FAILED".equalsIgnoreCase(webhookRequest.getStatus())) {
            payment.setStatus(Payment.PaymentStatus.FAILED);
            paymentRepository.save(payment);
            log.info("Payment {} marked as FAILED", payment.getId());
            
            // Optionally update order status to CANCELLED
            orderService.updateOrderStatus(webhookRequest.getOrderId(), Order.OrderStatus.CANCELLED);
            log.info("Order {} marked as CANCELLED", webhookRequest.getOrderId());
        }
    }
    
    public Payment getPaymentByOrderId(String orderId) {
        log.info("Fetching payment for order: {}", orderId);
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }
}
