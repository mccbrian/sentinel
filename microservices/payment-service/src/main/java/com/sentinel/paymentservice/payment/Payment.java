package com.sentinel.paymentservice.payment;

import com.sentinel.paymentservice.payment.risk.RiskVerdict;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PaymentStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Payment() {
    }

    private Payment(
            UUID id,
            UUID userId,
            BigDecimal amount,
            String currency,
            PaymentStatus status,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Payment create(UUID userId, BigDecimal amount, String currency) {

        Objects.requireNonNull(userId, "userId");
        Objects.requireNonNull(amount, "amount");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive.");
        }

        if (!"USD".equals(currency)) {
            throw new IllegalArgumentException("Only USD payments are supported.");
        }

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.UNNECESSARY);

        Instant now = Instant.now();

        return new Payment(
                UUID.randomUUID(),
                userId,
                normalizedAmount,
                currency,
                PaymentStatus.PENDING_RISK,
                now,
                now
        );
    }

    public void applyRiskVerdict(RiskVerdict verdict) {

        if (status != PaymentStatus.PENDING_RISK) {
            throw new IllegalStateException("Risk decision cannot be applied to payment in status: " + status);
        }

        this.status = switch (verdict) {
            case ALLOW -> PaymentStatus.RISK_APPROVED;
            case REVIEW -> PaymentStatus.UNDER_REVIEW;
            case BLOCK -> PaymentStatus.RISK_BLOCKED;
        };

        this.updatedAt = Instant.now();
    }

}