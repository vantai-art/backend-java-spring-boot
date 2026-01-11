package com.ngovantai.example909.service.impl;

import com.ngovantai.example909.dto.PaymentRequest;
import com.ngovantai.example909.service.PaymentService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Override
    public String createVNPayPayment(PaymentRequest request) {
        // TODO: Implement VNPay API integration
        // Docs: https://sandbox.vnpayment.vn/apis/
        String vnpUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
        return vnpUrl + "?vnp_Amount=" + request.getAmount().multiply(new java.math.BigDecimal("100"));
    }

    @Override
    public boolean verifyVNPayCallback(Map<String, String> params) {
        // TODO: Verify VNPay signature with vnp_SecureHash
        return true; // Placeholder
    }

    @Override
    public String createMoMoPayment(PaymentRequest request) {
        // TODO: Implement MoMo API integration
        // Docs: https://developers.momo.vn/
        return "https://test-payment.momo.vn/pay?amount=" + request.getAmount();
    }
}