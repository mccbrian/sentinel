package com.sentinel.paymentservice.payment;

public enum PaymentStatus {
    PENDING_RISK,
    RISK_APPROVED,
    UNDER_REVIEW,
    RISK_BLOCKED
}