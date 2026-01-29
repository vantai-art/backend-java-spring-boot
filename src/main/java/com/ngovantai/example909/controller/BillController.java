package com.ngovantai.example909.controller;

import com.ngovantai.example909.dto.BillDTO;
import com.ngovantai.example909.entity.Bill;
import com.ngovantai.example909.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class BillController {

    private final BillService billService;

    @GetMapping
    public ResponseEntity<List<Bill>> getAll() {
        return ResponseEntity.ok(billService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bill> getById(@PathVariable Long id) {
        try {
            Bill bill = billService.getById(id);
            return ResponseEntity.ok(bill);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Bill> create(@RequestBody BillDTO dto) {
        try {
            Bill bill = billService.create(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(bill);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bill> update(@PathVariable Long id, @RequestBody BillDTO dto) {
        try {
            Bill bill = billService.update(id, dto);
            return ResponseEntity.ok(bill);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ⭐ THÊM MỚI - Tìm bill theo transaction ID
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<Bill> getByTransactionId(@PathVariable String transactionId) {
        Optional<Bill> bill = billService.findByTransactionId(transactionId);
        return bill.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ⭐ THÊM MỚI - Tìm bill theo order ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Bill> getByOrderId(@PathVariable Long orderId) {
        Optional<Bill> bill = billService.findByOrderId(orderId);
        return bill.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ⭐ THÊM MỚI - Cập nhật payment status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Bill> updatePaymentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            if (status == null || status.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            Bill bill = billService.updatePaymentStatus(id, status);
            return ResponseEntity.ok(bill);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> export(@PathVariable Long id) {
        try (ByteArrayInputStream bis = billService.exportPdf(id)) {
            byte[] pdfBytes = bis.readAllBytes();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bill-" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}