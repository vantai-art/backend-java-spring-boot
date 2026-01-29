package com.ngovantai.example909.controller;

import com.ngovantai.example909.entity.Bill;
import com.ngovantai.example909.repository.BillRepository;
import com.ngovantai.example909.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    private final PaymentService paymentService;
    private final BillRepository billRepository; // ⭐ THÊM DÒNG NÀY

    /**
     * Check payment status by transaction ID
     * GET /api/payments/check/{transactionId}?method=VNPAY&amount=260000
     */
    @GetMapping("/check/{transactionId}")
    public ResponseEntity<Map<String, Object>> checkPaymentStatus(
            @PathVariable String transactionId,
            @RequestParam String method,
            @RequestParam BigDecimal amount) {

        log.info("📥 Received payment check request - TxnID: {}, Method: {}, Amount: {}",
                transactionId, method, amount);

        Map<String, Object> response = paymentService.checkPaymentStatus(transactionId, method, amount);
        return ResponseEntity.ok(response);
    }

    /**
     * Get bill payment status
     * GET /api/payments/status/{billId}
     */
    @GetMapping("/status/{billId}")
    public ResponseEntity<Map<String, Object>> getBillPaymentStatus(@PathVariable Long billId) {
        log.info("📥 Received bill status request - BillID: {}", billId);

        Map<String, Object> response = paymentService.getBillPaymentStatus(billId);
        return ResponseEntity.ok(response);
    }

    /**
     * VNPay callback endpoint
     * POST /api/payments/vnpay/callback
     */
    @PostMapping("/vnpay/callback")
    public ResponseEntity<Map<String, Object>> vnpayCallback(@RequestParam Map<String, String> params) {
        log.info("📥 VNPay callback received: {}", params);

        try {
            boolean isValid = paymentService.verifyVNPayCallback(params);

            if (isValid && "00".equals(params.get("vnp_ResponseCode"))) {
                String txnId = params.get("vnp_TxnRef");

                // Cập nhật bill status
                Optional<Bill> billOpt = billRepository.findByTransactionId(txnId);
                if (billOpt.isPresent()) {
                    Bill bill = billOpt.get();
                    bill.setPaymentStatus(Bill.PaymentStatus.PAID);
                    billRepository.save(bill);

                    log.info("✅ Payment confirmed for transaction: {}", txnId);
                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Payment confirmed",
                            "transactionId", txnId));
                } else {
                    log.warn("⚠️ Bill not found for transaction: {}", txnId);
                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Transaction valid but bill not found"));
                }
            }

            log.warn("❌ Invalid VNPay callback or payment failed");
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "failed",
                    "message", "Invalid signature or payment failed"));

        } catch (Exception e) {
            log.error("❌ Error processing VNPay callback: ", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    /**
     * MoMo callback endpoint
     * POST /api/payments/momo/callback
     */
    @PostMapping("/momo/callback")
    public ResponseEntity<Map<String, Object>> momoCallback(@RequestBody Map<String, Object> params) {
        log.info("📥 MoMo callback received: {}", params);

        try {
            Integer resultCode = (Integer) params.get("resultCode");

            if (resultCode != null && resultCode == 0) {
                String orderId = (String) params.get("orderId");

                // Cập nhật bill status
                Optional<Bill> billOpt = billRepository.findByTransactionId(orderId);
                if (billOpt.isPresent()) {
                    Bill bill = billOpt.get();
                    bill.setPaymentStatus(Bill.PaymentStatus.PAID);
                    billRepository.save(bill);

                    log.info("✅ MoMo payment confirmed for order: {}", orderId);
                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Payment confirmed",
                            "orderId", orderId));
                } else {
                    log.warn("⚠️ Bill not found for order: {}", orderId);
                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Transaction valid but bill not found"));
                }
            }

            log.warn("❌ MoMo payment failed with result code: {}", resultCode);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "failed",
                    "message", "Payment failed",
                    "resultCode", resultCode != null ? resultCode : -1));

        } catch (Exception e) {
            log.error("❌ Error processing MoMo callback: ", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    /**
     * PayOS callback endpoint
     * POST /api/payments/payos/callback
     */
    @PostMapping("/payos/callback")
    public ResponseEntity<Map<String, Object>> payosCallback(@RequestBody Map<String, Object> params) {
        log.info("📥 PayOS callback received: {}", params);

        try {
            String status = (String) params.get("status");
            String orderCode = (String) params.get("orderCode");

            if ("PAID".equals(status) && orderCode != null) {
                Optional<Bill> billOpt = billRepository.findByTransactionId(orderCode);
                if (billOpt.isPresent()) {
                    Bill bill = billOpt.get();
                    bill.setPaymentStatus(Bill.PaymentStatus.PAID);
                    billRepository.save(bill);

                    log.info("✅ PayOS payment confirmed for order: {}", orderCode);
                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Payment confirmed",
                            "orderCode", orderCode));
                }
            }

            return ResponseEntity.badRequest().body(Map.of(
                    "status", "failed",
                    "message", "Payment not confirmed"));

        } catch (Exception e) {
            log.error("❌ Error processing PayOS callback: ", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    @PostMapping("/simulate/{transactionId}/pay")
    public ResponseEntity<Map<String, String>> simulatePaymentSuccess(
            @PathVariable String transactionId,
            @RequestBody Map<String, String> request) {

        log.info("🎮 Simulate payment success: {}", transactionId);

        // Trong thực tế, bạn sẽ cập nhật database
        // Ở đây chỉ trả về success để test frontend

        return ResponseEntity.ok(Map.of(
                "transactionId", transactionId,
                "status", "PAID",
                "amount", request.getOrDefault("amount", "0"),
                "message", "✅ Mô phỏng thanh toán thành công",
                "transactionTime", LocalDateTime.now().toString(),
                "note", "Đây là kết quả mô phỏng, không phải thanh toán thật"));
    }
}