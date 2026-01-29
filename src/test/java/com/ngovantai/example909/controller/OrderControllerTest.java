package com.ngovantai.example909.controller;

import com.ngovantai.example909.dto.OrderDto;
import com.ngovantai.example909.entity.Order;
import com.ngovantai.example909.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "test", roles = { "EMPLOYEE" })
    void createOrder_Success() throws Exception {
        OrderDto orderDto = OrderDto.builder()
                .tableId(1L)
                .totalAmount(BigDecimal.valueOf(100000))
                .status("PENDING")
                .build();

        Order order = Order.builder()
                .id(1L)
                .totalAmount(BigDecimal.valueOf(100000))
                .build();

        when(orderService.createOrder(any(OrderDto.class), any(String.class)))
                .thenReturn(order);

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(orderDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.totalAmount").value(100000));
    }

    @Test
    @WithMockUser(username = "test", roles = { "EMPLOYEE" })
    void getAllOrders_Success() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk());
    }

    @Test
    void createOrder_Unauthorized() throws Exception {
        OrderDto orderDto = OrderDto.builder()
                .tableId(1L)
                .totalAmount(BigDecimal.valueOf(100000))
                .build();

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(orderDto)))
                .andExpect(status().isUnauthorized());
    }
}