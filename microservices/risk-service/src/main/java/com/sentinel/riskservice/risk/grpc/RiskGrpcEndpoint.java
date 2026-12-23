package com.sentinel.riskservice.risk.grpc;

import com.sentinel.contracts.risk.v1.EvaluateRiskRequest;
import com.sentinel.contracts.risk.v1.EvaluateRiskResponse;
import com.sentinel.contracts.risk.v1.RiskDecision;
import com.sentinel.contracts.risk.v1.RiskEvaluationServiceGrpc;

import com.sentinel.riskservice.risk.RiskAssessment;
import com.sentinel.riskservice.risk.RiskEvaluationService;
import com.sentinel.riskservice.risk.RiskOutcome;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.springframework.grpc.server.service.GrpcService;

import java.util.UUID;

@GrpcService
public class RiskGrpcEndpoint extends RiskEvaluationServiceGrpc.RiskEvaluationServiceImplBase {

    private final RiskEvaluationService riskEvaluationService;

    public RiskGrpcEndpoint(
            RiskEvaluationService riskEvaluationService) {

        this.riskEvaluationService = riskEvaluationService;
    }

    @Override
    public void evaluateRisk(
            EvaluateRiskRequest request,
            StreamObserver<EvaluateRiskResponse> responseObserver) {

        try {
            // Validate identifiers at the transport boundary.
            UUID.fromString(request.getPaymentId());
            UUID.fromString(request.getUserId());

            // Delegate business decisions to the domain service.
            RiskAssessment assessment = riskEvaluationService.evaluate(
                    request.getAmountMinorUnits(),
                    request.getCurrency()
            );

            EvaluateRiskResponse response =
                    EvaluateRiskResponse.newBuilder()
                            .setPaymentId(request.getPaymentId())
                            .setDecision(toGrpcDecision(assessment.outcome()))
                            .setReasonCode(assessment.reasonCode())
                            .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (IllegalArgumentException ex) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(ex.getMessage())
                            .asRuntimeException()
            );
        }
    }

    private RiskDecision toGrpcDecision(RiskOutcome outcome) {
        return switch (outcome) {
            case ALLOW -> RiskDecision.ALLOW;
            case REVIEW -> RiskDecision.REVIEW;
            case BLOCK -> RiskDecision.BLOCK;
        };
    }
}