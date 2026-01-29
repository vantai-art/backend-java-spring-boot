package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.BillDTO;
import com.ngovantai.example909.entity.Bill;
import com.ngovantai.example909.entity.Order;
import com.ngovantai.example909.repository.BillRepository;
import com.ngovantai.example909.repository.OrderRepository;
import com.ngovantai.example909.service.impl.BillServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private BillServiceImpl billService;

    private Order testOrder;
    private Bill testBill;
    private BillDTO testBillDTO;

    @BeforeEach
    void setUp() {
        testOrder = Order.builder()
                .id(1L)
                .totalAmount(new BigDecimal("100000"))
                .build();

        testBill = Bill.builder()
                .id(1L)
                .order(testOrder)
                .totalAmount(new BigDecimal("100000"))
                .paymentMethod(Bill.PaymentMethod.CASH)
                .paymentStatus(Bill.PaymentStatus.PENDING)
                .transactionId("TXN001")
                .issuedAt(LocalDateTime.now())
                .build();

        testBillDTO = BillDTO.builder()
                .orderId(1L)
                .totalAmount(new BigDecimal("100000"))
                .paymentMethod("CASH")
                .paymentStatus("PENDING")
                .transactionId("TXN001")
                .build();
    }

    @Test
    void createBill_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(billRepository.save(any(Bill.class))).thenReturn(testBill);

        // When
        Bill result = billService.create(testBillDTO);

        // Then
        assertNotNull(result);
        assertEquals(new BigDecimal("100000"), result.getTotalAmount());
        assertEquals(Bill.PaymentMethod.CASH, result.getPaymentMethod());
        assertEquals(Bill.PaymentStatus.PENDING, result.getPaymentStatus());
        verify(orderRepository, times(1)).findById(1L);
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void createBill_OrderNotFound_ThrowsException() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());
        testBillDTO.setOrderId(999L);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> billService.create(testBillDTO));

        assertTrue(exception.getMessage().contains("Order not found"));
        verify(billRepository, never()).save(any(Bill.class));
    }

    @Test
    void createBill_InvalidPaymentMethod_ThrowsException() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        testBillDTO.setPaymentMethod("INVALID_METHOD");

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> billService.create(testBillDTO));

        assertTrue(exception.getMessage().contains("Invalid payment method"));
    }

    @Test
    void getById_Success() {
        // Given
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        // When
        Bill result = billService.getById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TXN001", result.getTransactionId());
        verify(billRepository, times(1)).findById(1L);
    }

    @Test
    void getById_NotFound_ThrowsException() {
        // Given
        when(billRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> billService.getById(999L));

        assertTrue(exception.getMessage().contains("Bill not found"));
    }

    @Test
    void getAll_ReturnsListOfBills() {
        // Given
        Bill bill2 = Bill.builder()
                .id(2L)
                .totalAmount(new BigDecimal("200000"))
                .paymentMethod(Bill.PaymentMethod.VNPAY)
                .build();

        when(billRepository.findAll()).thenReturn(Arrays.asList(testBill, bill2));

        // When
        List<Bill> result = billService.getAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(Bill.PaymentMethod.CASH, result.get(0).getPaymentMethod());
        assertEquals(Bill.PaymentMethod.VNPAY, result.get(1).getPaymentMethod());
        verify(billRepository, times(1)).findAll();
    }

    @Test
    void updatePaymentStatus_Success() {
        // Given
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));
        when(billRepository.save(any(Bill.class))).thenReturn(testBill);

        // When
        Bill result = billService.updatePaymentStatus(1L, "PAID");

        // Then
        assertNotNull(result);
        assertEquals(Bill.PaymentStatus.PAID, result.getPaymentStatus());
        verify(billRepository, times(1)).findById(1L);
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void updatePaymentStatus_InvalidStatus_ThrowsException() {
        // Given
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> billService.updatePaymentStatus(1L, "INVALID_STATUS"));

        assertTrue(exception.getMessage().contains("Invalid payment status"));
    }

    @Test
    void findByTransactionId_Success() {
        // Given
        when(billRepository.findByTransactionId("TXN001"))
                .thenReturn(Optional.of(testBill));

        // When
        Optional<Bill> result = billService.findByTransactionId("TXN001");

        // Then
        assertTrue(result.isPresent());
        assertEquals("TXN001", result.get().getTransactionId());
        verify(billRepository, times(1)).findByTransactionId("TXN001");
    }

    @Test
    void findByTransactionId_NotFound_ReturnsEmpty() {
        // Given
        when(billRepository.findByTransactionId("NOTFOUND"))
                .thenReturn(Optional.empty());

        // When
        Optional<Bill> result = billService.findByTransactionId("NOTFOUND");

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void findByOrderId_Success() {
        // Given
        when(billRepository.findByOrderId(1L)).thenReturn(Optional.of(testBill));

        // When
        Optional<Bill> result = billService.findByOrderId(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getOrder().getId());
        verify(billRepository, times(1)).findByOrderId(1L);
    }

    @Test
    void updateBill_Success() {
        // Given
        when(billRepository.findById(1L)).thenReturn(Optional.of(testBill));
        when(billRepository.save(any(Bill.class))).thenReturn(testBill);

        BillDTO updateDTO = BillDTO.builder()
                .totalAmount(new BigDecimal("150000"))
                .paymentMethod("VNPAY")
                .paymentStatus("PAID")
                .notes("Updated note")
                .build();

        // When
        Bill result = billService.update(1L, updateDTO);

        // Then
        assertNotNull(result);
        verify(billRepository, times(1)).findById(1L);
        verify(billRepository, times(1)).save(any(Bill.class));
    }

    @Test
    void createBill_WithNullAmount_UsesZero() {
        // Given
        testBillDTO.setTotalAmount(null);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> {
            Bill savedBill = invocation.getArgument(0);
            assertEquals(BigDecimal.ZERO, savedBill.getTotalAmount());
            return savedBill;
        });

        // When
        Bill result = billService.create(testBillDTO);

        // Then
        assertNotNull(result);
        verify(billRepository, times(1)).save(any(Bill.class));
    }
}