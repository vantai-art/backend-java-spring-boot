package com.ngovantai.example909.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "order_id")
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "items" })
    private Order order;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Column(unique = true, length = 100)
    private String transactionId; // ⭐ THÊM MỚI - Mã giao dịch từ payment gateway

    private LocalDateTime issuedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.issuedAt == null) {
            this.issuedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum PaymentMethod {
        CASH, // Tiền mặt
        VNPAY, // VNPay
        MOMO, // MoMo
        PAYOS, // PayOS
        BANK_TRANSFER, // Chuyển khoản ngân hàng
        CARD // Thẻ
    }

    public enum PaymentStatus {
        PENDING, // Chờ thanh toán
        PAID, // Đã thanh toán
        COMPLETED, // Hoàn thành
        FAILED, // Thất bại
        REFUNDED // Đã hoàn tiền
    }
}