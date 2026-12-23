package com.sentinel.paymentservice;

import com.sentinel.contracts.risk.v1.RiskEvaluationServiceGrpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.client.ImportGrpcClients;

@SpringBootApplication
@ImportGrpcClients(target = "risk-service", types = RiskEvaluationServiceGrpc.RiskEvaluationServiceBlockingStub.class)
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}