package com.ngovantai.example909.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillDTO {
    private Long id;
    private Long orderId;
    private BigDecimal totalAmount;
    private String paymentMethod; // CASH, VNPAY, MOMO, PAYOS
    private String paymentStatus; // PENDING, PAID, COMPLETED, FAILED
    private String transactionId; // ⭐ THÊM MỚI
    private LocalDateTime issuedAt;
    private String notes;
}