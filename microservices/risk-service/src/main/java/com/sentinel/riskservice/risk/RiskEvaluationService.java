package com.sentinel.riskservice.risk;

import org.springframework.stereotype.Service;

@Service
public class RiskEvaluationService {

    private static final long REVIEW_THRESHOLD = 500_000L;
    private static final long BLOCK_THRESHOLD = 5_000_000L;

    public RiskAssessment evaluate(
            long amountMinorUnits,
            String currency) {

        if (amountMinorUnits <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive."
            );
        }

        if (!"USD".equals(currency)) {
            throw new IllegalArgumentException(
                    "Only USD payments are supported."
            );
        }

        if (amountMinorUnits >= BLOCK_THRESHOLD) {
            return new RiskAssessment(
                    RiskOutcome.BLOCK,
                    "AMOUNT_LIMIT_EXCEEDED"
            );
        }

        if (amountMinorUnits >= REVIEW_THRESHOLD) {
            return new RiskAssessment(
                    RiskOutcome.REVIEW,
                    "ELEVATED_AMOUNT"
            );
        }

        return new RiskAssessment(
                RiskOutcome.ALLOW,
                "STANDARD_AMOUNT"
        );
    }
}