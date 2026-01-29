package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.PaymentRequest;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentService {
    String createVNPayPayment(PaymentRequest request);

    boolean verifyVNPayCallback(Map<String, String> params);

    String createMoMoPayment(PaymentRequest request);

    Map<String, Object> checkPaymentStatus(String transactionId, String method, BigDecimal amount);

    Map<String, Object> getBillPaymentStatus(Long billId);
}