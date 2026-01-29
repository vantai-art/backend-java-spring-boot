package com.ngovantai.example909.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.ngovantai.example909.dto.BillDTO;
import com.ngovantai.example909.entity.Bill;
import com.ngovantai.example909.entity.Order;
import com.ngovantai.example909.repository.BillRepository;
import com.ngovantai.example909.repository.OrderRepository;
import com.ngovantai.example909.service.BillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillRepository billRepository;
    private final OrderRepository orderRepository;

    @Override
    public List<Bill> getAll() {
        return billRepository.findAll();
    }

    @Override
    public Bill getById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Bill not found with id: " + id));
    }

    @Override
    @Transactional
    public Bill create(BillDTO dto) {
        Order order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new RuntimeException("❌ Order not found with id: " + dto.getOrderId()));

        // Validate payment method
        Bill.PaymentMethod paymentMethod;
        try {
            paymentMethod = Bill.PaymentMethod.valueOf(dto.getPaymentMethod().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("❌ Invalid payment method: " + dto.getPaymentMethod());
        }

        // Validate payment status
        Bill.PaymentStatus paymentStatus;
        try {
            paymentStatus = Bill.PaymentStatus.valueOf(dto.getPaymentStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("❌ Invalid payment status: " + dto.getPaymentStatus());
        }

        Bill bill = Bill.builder()
                .order(order)
                .totalAmount(dto.getTotalAmount() != null ? dto.getTotalAmount() : BigDecimal.ZERO)
                .paymentMethod(paymentMethod)
                .paymentStatus(paymentStatus)
                .transactionId(dto.getTransactionId())
                .issuedAt(dto.getIssuedAt() != null ? dto.getIssuedAt() : LocalDateTime.now())
                .notes(dto.getNotes())
                .build();

        Bill savedBill = billRepository.save(bill);
        log.info("✅ Created bill #{} for order #{} - Method: {} - Status: {}",
                savedBill.getId(), order.getId(), paymentMethod, paymentStatus);

        return savedBill;
    }

    @Override
    @Transactional
    public Bill update(Long id, BillDTO dto) {
        Bill bill = getById(id);

        if (dto.getTotalAmount() != null) {
            bill.setTotalAmount(dto.getTotalAmount());
        }

        if (dto.getPaymentMethod() != null) {
            try {
                bill.setPaymentMethod(Bill.PaymentMethod.valueOf(dto.getPaymentMethod().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("❌ Invalid payment method: " + dto.getPaymentMethod());
            }
        }

        if (dto.getPaymentStatus() != null) {
            try {
                bill.setPaymentStatus(Bill.PaymentStatus.valueOf(dto.getPaymentStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("❌ Invalid payment status: " + dto.getPaymentStatus());
            }
        }

        if (dto.getTransactionId() != null) {
            bill.setTransactionId(dto.getTransactionId());
        }

        if (dto.getNotes() != null) {
            bill.setNotes(dto.getNotes());
        }

        Bill updatedBill = billRepository.save(bill);
        log.info("✅ Updated bill #{}", updatedBill.getId());

        return updatedBill;
    }

    @Override
    public Optional<Bill> findByTransactionId(String transactionId) {
        return billRepository.findByTransactionId(transactionId);
    }

    @Override
    public Optional<Bill> findByOrderId(Long orderId) {
        return billRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional
    public Bill updatePaymentStatus(Long billId, String status) {
        Bill bill = getById(billId);

        try {
            Bill.PaymentStatus paymentStatus = Bill.PaymentStatus.valueOf(status.toUpperCase());
            bill.setPaymentStatus(paymentStatus);

            Bill updatedBill = billRepository.save(bill);
            log.info("✅ Updated payment status for bill #{} to {}", billId, status);

            return updatedBill;
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("❌ Invalid payment status: " + status);
        }
    }

    @Override
    public ByteArrayInputStream exportPdf(Long billId) {
        Bill bill = getById(billId);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            // Header
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.ORANGE);
            Paragraph title = new Paragraph("☕ COFFEE BLEND - HOA DON", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            // Bill Info
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            document.add(new Paragraph("Ma hoa don: " + bill.getId(), boldFont));
            document.add(new Paragraph("Ma don hang: " + bill.getOrder().getId(), normalFont));
            document.add(new Paragraph("Tong tien: " + bill.getTotalAmount() + " VND", boldFont));
            document.add(new Paragraph("Phuong thuc: " + bill.getPaymentMethod(), normalFont));
            document.add(new Paragraph("Trang thai: " + bill.getPaymentStatus(), normalFont));

            if (bill.getTransactionId() != null && !bill.getTransactionId().isEmpty()) {
                document.add(new Paragraph("Ma giao dich: " + bill.getTransactionId(), normalFont));
            }

            document.add(new Paragraph("Ngay xuat: " + bill.getIssuedAt(), normalFont));

            if (bill.getNotes() != null && !bill.getNotes().isEmpty()) {
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Ghi chu: " + bill.getNotes(), normalFont));
            }

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("Cam on quy khach! Hen gap lai!", normalFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();

            log.info("✅ Exported PDF for bill #{}", billId);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            log.error("❌ Error exporting PDF for bill #{}: {}", billId, e.getMessage());
            throw new RuntimeException("❌ Error exporting PDF: " + e.getMessage());
        }
    }
}