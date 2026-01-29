package com.ngovantai.example909.service.impl;

import com.ngovantai.example909.dto.PaymentRequest;
import com.ngovantai.example909.entity.Bill;
import com.ngovantai.example909.repository.BillRepository;
import com.ngovantai.example909.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final BillRepository billRepository;

    // Lưu trữ tạm thời các giao dịch đang chờ (thay cho database)
    private final Map<String, PaymentSimulation> paymentSimulations = new ConcurrentHashMap<>();
    private final Random random = new Random();

    @Override
    public String createVNPayPayment(PaymentRequest request) {
        String vnpUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
        String vnp_TmnCode = "DEMO123456";

        // Tạo transaction ID
        String transactionId = "VNPAY_" + System.currentTimeMillis() + "_" + random.nextInt(1000);

        // Lưu simulation
        paymentSimulations.put(transactionId, new PaymentSimulation(
                transactionId, request.getAmount(), "VNPAY", request.getBillId()));

        return vnpUrl + "?vnp_Amount=" + request.getAmount().multiply(new BigDecimal("100"))
                + "&vnp_Command=pay"
                + "&vnp_TxnRef=" + transactionId
                + "&vnp_OrderInfo=Thanh+toan+hoa+don+" + request.getBillId()
                + "&vnp_TmnCode=" + vnp_TmnCode
                + "&vnp_ReturnUrl=http://localhost:8080/api/payments/vnpay/callback"
                + "&vnp_IpAddr=127.0.0.1"
                + "&vnp_CreateDate="
                + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    @Override
    public boolean verifyVNPayCallback(Map<String, String> params) {
        String vnp_ResponseCode = params.get("vnp_ResponseCode");
        String vnp_TxnRef = params.get("vnp_TxnRef");

        boolean isSuccess = "00".equals(vnp_ResponseCode);

        if (isSuccess && vnp_TxnRef != null) {
            PaymentSimulation sim = paymentSimulations.get(vnp_TxnRef);
            if (sim != null) {
                sim.setPaid(true);
                sim.setPaidAt(LocalDateTime.now());
                log.info("✅ VNPay payment successful: {}", vnp_TxnRef);
            }
        }

        return isSuccess;
    }

    @Override
    public String createMoMoPayment(PaymentRequest request) {
        // Tạo transaction ID cho MoMo
        String transactionId = "MOMO_" + System.currentTimeMillis() + "_" + random.nextInt(1000);

        // Lưu simulation
        paymentSimulations.put(transactionId, new PaymentSimulation(
                transactionId, request.getAmount(), "MOMO", request.getBillId()));

        // Tạo Mã QR MoMo đúng chuẩn (số điện thoại + số tiền)
        String momoPhone = "0328778198"; // Số điện thoại MoMo nhận tiền
        String note = "Thanh toan hoa don " + request.getBillId();

        // Format cho MoMo: 2|99|{phone}|||0|0|{amount}|{note}
        String momoData = String.format("2|99|%s|||0|0|%d|%s",
                momoPhone,
                request.getAmount().intValue(),
                note);

        // URL tạo QR MoMo
        String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=300x300&data="
                + java.net.URLEncoder.encode(momoData, java.nio.charset.StandardCharsets.UTF_8);

        return qrUrl;
    }

    @Override
    public Map<String, Object> checkPaymentStatus(String transactionId, String method, BigDecimal expectedAmount) {
        Map<String, Object> response = new HashMap<>();

        log.info("🔍 Checking payment: TxnID={}, Method={}, Expected={}",
                transactionId, method, expectedAmount);

        try {
            // 1. Kiểm tra trong database (bill đã thanh toán)
            Optional<Bill> billOpt = billRepository.findByTransactionId(transactionId);
            if (billOpt.isPresent() && "PAID".equals(billOpt.get().getPaymentStatus().name())) {
                Bill bill = billOpt.get();
                response.put("status", "PAID");
                response.put("amount", bill.getTotalAmount());
                response.put("message", "✅ Đã thanh toán");
                response.put("transactionTime", bill.getIssuedAt());
                return response;
            }

            // 2. Kiểm tra trong simulation (cho demo)
            PaymentSimulation sim = paymentSimulations.get(transactionId);

            if (sim != null) {
                // DEMO: Tự động đánh dấu đã thanh toán sau một thời gian (giả lập khách chuyển)
                if (!sim.isPaid() && sim.shouldAutoComplete()) {
                    sim.setPaid(true);
                    sim.setPaidAt(LocalDateTime.now());
                    log.info("🎉 Auto-completed payment simulation: {}", transactionId);
                }

                if (sim.isPaid()) {
                    response.put("status", "PAID");
                    response.put("amount", sim.getAmount());
                    response.put("message", "✅ Thanh toán thành công!");
                    response.put("transactionTime", sim.getPaidAt());
                    response.put("method", sim.getMethod());

                    // Cập nhật vào database
                    updateBillPaymentStatus(transactionId, sim);

                    return response;
                }
            }

            // 3. Chưa thanh toán
            response.put("status", "PENDING");
            response.put("amount", 0);
            response.put("message", "⏳ Chưa thanh toán - Vui lòng quét mã QR và chuyển tiền");

            // Demo: Có 30% chance tự động thành công sau 10s (để test)
            if (sim != null && sim.shouldRandomSuccess()) {
                response.put("hint", "💡 Demo: Hệ thống sẽ tự động phát hiện thanh toán sau vài giây...");
            }

        } catch (Exception e) {
            log.error("❌ Error checking payment: ", e);
            response.put("status", "ERROR");
            response.put("amount", 0);
            response.put("message", "Lỗi hệ thống: " + e.getMessage());
        }

        return response;
    }

    @Override
    public Map<String, Object> getBillPaymentStatus(Long billId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<Bill> billOpt = billRepository.findById(billId);

            if (billOpt.isEmpty()) {
                response.put("status", "NOT_FOUND");
                response.put("message", "Không tìm thấy hóa đơn");
                return response;
            }

            Bill bill = billOpt.get();
            response.put("status", bill.getPaymentStatus().name());
            response.put("amount", bill.getTotalAmount());
            response.put("paymentMethod", bill.getPaymentMethod().name());
            response.put("transactionId", bill.getTransactionId());
            response.put("issuedAt", bill.getIssuedAt());
            response.put("message", getStatusMessage(bill.getPaymentStatus()));

        } catch (Exception e) {
            log.error("❌ Error getting bill status: ", e);
            response.put("status", "ERROR");
            response.put("message", "Lỗi: " + e.getMessage());
        }

        return response;
    }

    // ==================== HELPER METHODS ====================

    private void updateBillPaymentStatus(String transactionId, PaymentSimulation sim) {
        try {
            Optional<Bill> billOpt = billRepository.findByTransactionId(transactionId);
            if (billOpt.isPresent()) {
                Bill bill = billOpt.get();
                bill.setPaymentStatus(Bill.PaymentStatus.PAID);
                bill.setIssuedAt(LocalDateTime.now());
                billRepository.save(bill);
                log.info("✅ Updated bill #{}, TxnID: {}", bill.getId(), transactionId);
            } else {
                // Tạo bill mới nếu chưa có
                Bill newBill = Bill.builder()
                        .transactionId(transactionId)
                        .totalAmount(sim.getAmount())
                        .paymentMethod(Bill.PaymentMethod.valueOf(sim.getMethod()))
                        .paymentStatus(Bill.PaymentStatus.PAID)
                        .issuedAt(LocalDateTime.now())
                        .notes("Tự động tạo từ payment simulation")
                        .build();
                billRepository.save(newBill);
                log.info("✅ Created new bill for TxnID: {}", transactionId);
            }
        } catch (Exception e) {
            log.error("❌ Error updating bill: {}", e.getMessage());
        }
    }

    private String getStatusMessage(Bill.PaymentStatus status) {
        switch (status) {
            case PAID:
                return "✅ Đã thanh toán";
            case COMPLETED:
                return "✅ Hoàn thành";
            case PENDING:
                return "⏳ Chờ thanh toán";
            case FAILED:
                return "❌ Thất bại";
            default:
                return "📋 " + status.name();
        }
    }

    // ==================== INNER CLASS FOR SIMULATION ====================

    private static class PaymentSimulation {
        private final String transactionId;
        private final BigDecimal amount;
        private final String method;
        private final Long billId;
        private final LocalDateTime createdAt;
        private boolean paid;
        private LocalDateTime paidAt;

        public PaymentSimulation(String transactionId, BigDecimal amount, String method, Long billId) {
            this.transactionId = transactionId;
            this.amount = amount;
            this.method = method;
            this.billId = billId;
            this.createdAt = LocalDateTime.now();
            this.paid = false;
        }

        public boolean shouldAutoComplete() {
            // Tự động thành công sau 5-15 giây (demo)
            long secondsSinceCreation = java.time.Duration.between(createdAt, LocalDateTime.now()).getSeconds();
            return secondsSinceCreation >= 8; // 8 giây
        }

        public boolean shouldRandomSuccess() {
            // 30% chance để hint cho demo
            return new Random().nextInt(100) < 30;
        }

        // Getters and setters
        public String getTransactionId() {
            return transactionId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public String getMethod() {
            return method;
        }

        public Long getBillId() {
            return billId;
        }

        public boolean isPaid() {
            return paid;
        }

        public void setPaid(boolean paid) {
            this.paid = paid;
        }

        public LocalDateTime getPaidAt() {
            return paidAt;
        }

        public void setPaidAt(LocalDateTime paidAt) {
            this.paidAt = paidAt;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}