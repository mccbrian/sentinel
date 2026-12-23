package com.sentinel.paymentservice.payment;

import com.sentinel.paymentservice.payment.risk.RiskGrpcClient;
import com.sentinel.paymentservice.payment.risk.RiskVerdict;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
public class PaymentWorkflowService {

    private final PaymentService paymentService;
    private final RiskGrpcClient riskGrpcClient;

    public PaymentWorkflowService(PaymentService paymentService, RiskGrpcClient riskGrpcClient) {
        this.paymentService = paymentService;
        this.riskGrpcClient = riskGrpcClient;
    }

    public Payment create(UUID userId, BigDecimal amount, String currency) {

        // Persist the initial payment in its own transaction.
        Payment payment = paymentService.create(userId, amount, currency);

        try {
            RiskVerdict verdict = riskGrpcClient.evaluate(payment);

            // Persist the risk outcome in a separate transaction.
            return paymentService.applyRiskVerdict(payment.getId(), verdict);

        } catch (StatusRuntimeException ex) {

            log.warn("Risk evaluation unavailable for payment {}: {}", payment.getId(), ex.getStatus().getCode());

            // No approval is inferred from a failed RPC.
            // The persisted payment remains PENDING_RISK.
            return payment;
        }
    }
}