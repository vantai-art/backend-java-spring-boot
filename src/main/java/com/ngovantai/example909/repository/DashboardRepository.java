package com.ngovantai.example909.repository;

import com.ngovantai.example909.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
// Giao diện SwaggerConfig.java http://localhost:8080/swagger-ui.html

@Repository
public interface DashboardRepository extends JpaRepository<Bill, Long> {

        // 1. Truy vấn phức tạp với GROUP BY và HAVING
        @Query("SELECT b.paymentMethod, COUNT(b), SUM(b.totalAmount) " +
                        "FROM Bill b " +
                        "WHERE b.issuedAt BETWEEN :start AND :end " +
                        "GROUP BY b.paymentMethod " +
                        "HAVING SUM(b.totalAmount) > :minRevenue")
        List<Object[]> getPaymentMethodStats(
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end,
                        @Param("minRevenue") BigDecimal minRevenue);

        // 2. Truy vấn với JOIN 3 bảng
        @Query("SELECT o.id, o.status, COUNT(oi), SUM(oi.subtotal) " +
                        "FROM Order o " +
                        "JOIN o.items oi " +
                        "JOIN o.table t " +
                        "WHERE o.createdAt >= :date " +
                        "GROUP BY o.id, o.status " +
                        "ORDER BY SUM(oi.subtotal) DESC")
        List<Object[]> getOrderDetailsWithItems(@Param("date") LocalDateTime date);

        // 3. Truy vấn với Subquery
        @Query("SELECT p.name, p.price, " +
                        "(SELECT COUNT(oi) FROM OrderItem oi WHERE oi.product = p) as salesCount " +
                        "FROM Product p " +
                        "WHERE p.isActive = true " +
                        "ORDER BY salesCount DESC")
        List<Object[]> getProductSalesRanking();

        // 4. Truy vấn với CASE WHEN
        @Query("SELECT " +
                        "CASE " +
                        "  WHEN b.totalAmount < 100000 THEN 'SMALL' " +
                        "  WHEN b.totalAmount BETWEEN 100000 AND 500000 THEN 'MEDIUM' " +
                        "  ELSE 'LARGE' " +
                        "END as sizeCategory, " +
                        "COUNT(b), AVG(b.totalAmount) " +
                        "FROM Bill b " +
                        "GROUP BY " +
                        "CASE " +
                        "  WHEN b.totalAmount < 100000 THEN 'SMALL' " +
                        "  WHEN b.totalAmount BETWEEN 100000 AND 500000 THEN 'MEDIUM' " +
                        "  ELSE 'LARGE' " +
                        "END")
        List<Object[]> getBillSizeAnalysis();
}