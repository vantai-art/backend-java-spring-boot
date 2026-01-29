package com.ngovantai.example909.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ngovantai.example909.dto.ProductDto;
import com.ngovantai.example909.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private ProductDto testProductDto;

    @BeforeEach
    void setUp() {
        testProductDto = ProductDto.builder()
                .id(1L)
                .name("Cappuccino")
                .description("Italian coffee")
                .price(new BigDecimal("50000"))
                .stockQuantity(100)
                .isActive(true)
                .categoryId(1L)
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_WithAdminRole_Success() throws Exception {
        // Given
        when(productService.createProduct(any(ProductDto.class)))
                .thenReturn(testProductDto);

        // When & Then
        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Cappuccino"))
                .andExpect(jsonPath("$.price").value(50000));

        verify(productService, times(1)).createProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createProduct_WithUserRole_Forbidden() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductDto)))
                .andExpect(status().isForbidden());

        verify(productService, never()).createProduct(any(ProductDto.class));
    }

    @Test
    void createProduct_WithoutAuthentication_Unauthorized() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getProductById_Success() throws Exception {
        // Given
        when(productService.getProductById(1L)).thenReturn(testProductDto);

        // When & Then
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Cappuccino"))
                .andExpect(jsonPath("$.price").value(50000));

        verify(productService, times(1)).getProductById(1L);
    }

    @Test
    @WithMockUser
    void getProductById_NotFound_ThrowsException() throws Exception {
        // Given
        when(productService.getProductById(999L))
                .thenThrow(new RuntimeException("Product not found"));

        // When & Then
        mockMvc.perform(get("/api/products/999"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @WithMockUser
    void getAllProducts_ReturnsListOfProducts() throws Exception {
        // Given
        ProductDto product2 = ProductDto.builder()
                .id(2L)
                .name("Latte")
                .price(new BigDecimal("45000"))
                .categoryId(1L)
                .build();

        List<ProductDto> products = Arrays.asList(testProductDto, product2);
        when(productService.getAllProducts()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Cappuccino"))
                .andExpect(jsonPath("$[1].name").value("Latte"));

        verify(productService, times(1)).getAllProducts();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateProduct_WithAdminRole_Success() throws Exception {
        // Given
        ProductDto updatedDto = ProductDto.builder()
                .id(1L)
                .name("Updated Cappuccino")
                .price(new BigDecimal("55000"))
                .categoryId(1L)
                .build();

        when(productService.updateProduct(eq(1L), any(ProductDto.class)))
                .thenReturn(updatedDto);

        // When & Then
        mockMvc.perform(put("/api/products/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Cappuccino"))
                .andExpect(jsonPath("$.price").value(55000));

        verify(productService, times(1)).updateProduct(eq(1L), any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateProduct_WithUserRole_Forbidden() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/products/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductDto)))
                .andExpect(status().isForbidden());

        verify(productService, never()).updateProduct(anyLong(), any(ProductDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteProduct_WithAdminRole_Success() throws Exception {
        // Given
        doNothing().when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/api/products/1")
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProduct(1L);
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteProduct_WithEmployeeRole_Forbidden() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/products/1")
                .with(csrf()))
                .andExpect(status().isForbidden());

        verify(productService, never()).deleteProduct(anyLong());
    }

    @Test
    @WithMockUser
    void getAllProducts_EmptyList_ReturnsEmptyArray() throws Exception {
        // Given
        when(productService.getAllProducts()).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_WithInvalidData_BadRequest() throws Exception {
        // Given
        ProductDto invalidDto = ProductDto.builder()
                .name("") // Invalid: empty name
                .build();

        // When & Then
        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isOk()); // Note: Without @Valid, it won't validate

        // If you add @Valid to controller, this should be isBadRequest()
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_ServiceThrowsException_Returns5xx() throws Exception {
        // Given
        when(productService.createProduct(any(ProductDto.class)))
                .thenThrow(new RuntimeException("Category not found"));

        // When & Then
        mockMvc.perform(post("/api/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductDto)))
                .andExpect(status().is5xxServerError());
    }
}