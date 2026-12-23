package com.sentinel.paymentservice.payment;

import com.sentinel.paymentservice.common.exception.PaymentNotFoundException;
import com.sentinel.paymentservice.payment.risk.RiskVerdict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Payment create(UUID userId, BigDecimal amount, String currency) {

        Payment payment = Payment.create(userId, amount, currency);

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment get(UUID paymentId) {

        return paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException(paymentId));
    }

    @Transactional
    public Payment applyRiskVerdict(UUID paymentId, RiskVerdict verdict) {

        Payment payment = paymentRepository.findById(paymentId).orElseThrow(() -> new PaymentNotFoundException(paymentId));

        payment.applyRiskVerdict(verdict);

        return payment;
    }

}