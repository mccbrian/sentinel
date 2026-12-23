package com.sentinel.paymentservice.payment;

import com.sentinel.paymentservice.payment.dto.CreatePaymentRequest;
import com.sentinel.paymentservice.payment.dto.PaymentResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentWorkflowService paymentWorkflowService;

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {

        Payment payment = paymentWorkflowService.create(request.userId(), request.amount(), request.currency());

        URI location = URI.create("/api/v1/payments/" + payment.getId());

        return ResponseEntity.created(location).body(PaymentResponse.from(payment));
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getPayment(@PathVariable UUID paymentId) {

        Payment payment = paymentService.get(paymentId);

        return PaymentResponse.from(payment);
    }
}