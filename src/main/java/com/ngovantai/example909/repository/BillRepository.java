package com.ngovantai.example909.repository;

import com.ngovantai.example909.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    // Tìm bill theo transaction ID
    Optional<Bill> findByTransactionId(String transactionId);

    // Tìm bill theo order ID
    Optional<Bill> findByOrderId(Long orderId);

    // Tìm tất cả bills theo payment status
    List<Bill> findByPaymentStatus(Bill.PaymentStatus paymentStatus);

    // Tìm tất cả bills theo payment method
    List<Bill> findByPaymentMethod(Bill.PaymentMethod paymentMethod);
}