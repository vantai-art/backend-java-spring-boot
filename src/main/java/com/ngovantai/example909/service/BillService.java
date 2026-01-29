package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.BillDTO;
import com.ngovantai.example909.entity.Bill;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;

public interface BillService {
    List<Bill> getAll();

    Bill getById(Long id);

    Bill create(BillDTO dto);

    Bill update(Long id, BillDTO dto);

    ByteArrayInputStream exportPdf(Long billId);

    // ⭐ THÊM MỚI - Các method cho payment check
    Optional<Bill> findByTransactionId(String transactionId);

    Optional<Bill> findByOrderId(Long orderId);

    Bill updatePaymentStatus(Long billId, String status);
}

// HATEOAS OrderHateoasController.java /api/v2/orders/1
