package com.sentinel.riskservice.risk;

public record RiskAssessment(
        RiskOutcome outcome,
        String reasonCode
) {}