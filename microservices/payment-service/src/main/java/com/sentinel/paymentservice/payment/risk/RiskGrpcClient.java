package com.sentinel.paymentservice.payment.risk;

import com.sentinel.contracts.risk.v1.EvaluateRiskRequest;
import com.sentinel.contracts.risk.v1.EvaluateRiskResponse;
import com.sentinel.contracts.risk.v1.RiskEvaluationServiceGrpc;
import com.sentinel.paymentservice.payment.Payment;

import io.grpc.Status;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RiskGrpcClient {

    private final RiskEvaluationServiceGrpc
            .RiskEvaluationServiceBlockingStub stub;

    public RiskGrpcClient(
            RiskEvaluationServiceGrpc
                    .RiskEvaluationServiceBlockingStub stub) {

        this.stub = stub;
    }

    public RiskVerdict evaluate(Payment payment) {

        long amountMinorUnits = payment.getAmount()
                .movePointRight(2)
                .longValueExact();

        EvaluateRiskRequest request =
                EvaluateRiskRequest.newBuilder()
                        .setPaymentId(payment.getId().toString())
                        .setUserId(payment.getUserId().toString())
                        .setAmountMinorUnits(amountMinorUnits)
                        .setCurrency(payment.getCurrency())
                        .build();

        EvaluateRiskResponse response = stub
                .withDeadlineAfter(2, TimeUnit.SECONDS)
                .evaluateRisk(request);

        if (!payment.getId().toString()
                .equals(response.getPaymentId())) {

            throw Status.INTERNAL
                    .withDescription("Risk response payment ID mismatch")
                    .asRuntimeException();
        }

        return switch (response.getDecision()) {
            case ALLOW -> RiskVerdict.ALLOW;
            case REVIEW -> RiskVerdict.REVIEW;
            case BLOCK -> RiskVerdict.BLOCK;

            default -> throw Status.INTERNAL
                    .withDescription("Unsupported risk decision")
                    .asRuntimeException();
        };
    }
}