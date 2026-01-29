package com.ngovantai.example909.service;

import com.ngovantai.example909.controller.OrderWebSocketController;
import com.ngovantai.example909.dto.OrderDto;
import com.ngovantai.example909.entity.*;
import com.ngovantai.example909.repository.*;
import com.ngovantai.example909.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CoffeeTableRepository coffeeTableRepository;

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderWebSocketController webSocketController;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User testEmployee;
    private User testCustomer;
    private CoffeeTable testTable;
    private Order testOrder;
    private OrderDto testOrderDto;

    @BeforeEach
    void setUp() {
        testEmployee = User.builder()
                .id(1L)
                .username("employee1")
                .role(User.Role.EMPLOYEE)
                .build();

        testCustomer = User.builder()
                .id(2L)
                .username("customer1")
                .role(User.Role.USER)
                .build();

        testTable = CoffeeTable.builder()
                .id(1L)
                .number(5)
                .status(CoffeeTable.TableStatus.FREE)
                .build();

        testOrder = Order.builder()
                .id(1L)
                .table(testTable)
                .employee(testEmployee)
                .status(Order.Status.PENDING)
                .totalAmount(new BigDecimal("100000"))
                .build();

        testOrderDto = OrderDto.builder()
                .tableId(1L)
                .totalAmount(new BigDecimal("100000"))
                .notes("Test order")
                .build();
    }

    @Test
    void createOrder_ByEmployee_Success() {
        // Given
        when(userRepository.findByUsername("employee1"))
                .thenReturn(Optional.of(testEmployee));
        when(coffeeTableRepository.findById(1L))
                .thenReturn(Optional.of(testTable));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        doNothing().when(webSocketController).notifyNewOrder(any(Order.class));

        // When
        Order result = orderService.createOrder(testOrderDto, "employee1");

        // Then
        assertNotNull(result);
        assertEquals(Order.Status.PENDING, result.getStatus());
        assertNotNull(result.getEmployee());
        assertNull(result.getUser());
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(webSocketController, times(1)).notifyNewOrder(any(Order.class));
    }

    @Test
    void createOrder_ByCustomer_Success() {
        // Given
        when(userRepository.findByUsername("customer1"))
                .thenReturn(Optional.of(testCustomer));
        when(coffeeTableRepository.findById(1L))
                .thenReturn(Optional.of(testTable));

        Order customerOrder = Order.builder()
                .id(1L)
                .table(testTable)
                .user(testCustomer)
                .status(Order.Status.PENDING)
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(customerOrder);
        doNothing().when(webSocketController).notifyNewOrder(any(Order.class));

        // When
        Order result = orderService.createOrder(testOrderDto, "customer1");

        // Then
        assertNotNull(result);
        assertNull(result.getEmployee());
        assertNotNull(result.getUser());
        assertEquals("customer1", result.getUser().getUsername());
    }

    @Test
    void createOrder_UserNotFound_ThrowsException() {
        // Given
        when(userRepository.findByUsername("notfound"))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(testOrderDto, "notfound"));

        assertTrue(exception.getMessage().contains("Không tìm thấy user"));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_TableNotFound_ThrowsException() {
        // Given
        when(userRepository.findByUsername("employee1"))
                .thenReturn(Optional.of(testEmployee));
        when(coffeeTableRepository.findById(999L))
                .thenReturn(Optional.empty());
        testOrderDto.setTableId(999L);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(testOrderDto, "employee1"));

        assertTrue(exception.getMessage().contains("Table not found"));
    }

    @Test
    void createOrder_WithPromotion_Success() {
        // Given
        Promotion promotion = Promotion.builder()
                .id(1L)
                .name("Summer Sale")
                .discountPercentage(new BigDecimal("10"))
                .build();

        testOrderDto.setPromotionId(1L);

        when(userRepository.findByUsername("employee1"))
                .thenReturn(Optional.of(testEmployee));
        when(coffeeTableRepository.findById(1L))
                .thenReturn(Optional.of(testTable));
        when(promotionRepository.findById(1L))
                .thenReturn(Optional.of(promotion));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // When
        Order result = orderService.createOrder(testOrderDto, "employee1");

        // Then
        assertNotNull(result);
        verify(promotionRepository, times(1)).findById(1L);
    }

    @Test
    void getAllOrders_ReturnsListOfOrders() {
        // Given
        Order order2 = Order.builder()
                .id(2L)
                .table(testTable)
                .status(Order.Status.CONFIRMED)
                .build();

        when(orderRepository.findAll()).thenReturn(Arrays.asList(testOrder, order2));

        // When
        List<Order> result = orderService.getAllOrders();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void getOrderById_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // When
        Order result = orderService.getOrderById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void getOrderById_NotFound_ThrowsException() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class,
                () -> orderService.getOrderById(999L));
    }

    @Test
    void updateOrder_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        doNothing().when(webSocketController).notifyOrderUpdate(any(Order.class));

        OrderDto updateDto = OrderDto.builder()
                .status("CONFIRMED")
                .totalAmount(new BigDecimal("150000"))
                .notes("Updated notes")
                .build();

        // When
        Order result = orderService.updateOrder(1L, updateDto);

        // Then
        assertNotNull(result);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(webSocketController, times(1)).notifyOrderUpdate(any(Order.class));
    }

    @Test
    void deleteOrder_Success() {
        // Given
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        // When
        orderService.deleteOrder(1L);

        // Then
        verify(orderRepository, times(1)).existsById(1L);
        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteOrder_NotFound_ThrowsException() {
        // Given
        when(orderRepository.existsById(999L)).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.deleteOrder(999L));

        assertTrue(exception.getMessage().contains("Cannot delete"));
        verify(orderRepository, never()).deleteById(anyLong());
    }

    @Test
    void updateOrder_WithPromotion_Success() {
        // Given
        Promotion newPromotion = Promotion.builder()
                .id(2L)
                .name("New Promo")
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(promotionRepository.findById(2L)).thenReturn(Optional.of(newPromotion));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        OrderDto updateDto = OrderDto.builder()
                .promotionId(2L)
                .build();

        // When
        Order result = orderService.updateOrder(1L, updateDto);

        // Then
        assertNotNull(result);
        verify(promotionRepository, times(1)).findById(2L);
    }
}