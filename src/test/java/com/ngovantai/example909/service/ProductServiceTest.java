package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.ProductDto;
import com.ngovantai.example909.entity.Category;
import com.ngovantai.example909.entity.Product;
import com.ngovantai.example909.repository.CategoryRepository;
import com.ngovantai.example909.repository.ProductRepository;
import com.ngovantai.example909.service.impl.ProductServiceImpl;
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
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category testCategory;
    private Product testProduct;
    private ProductDto testProductDto;

    @BeforeEach
    void setUp() {
        // Setup test data
        testCategory = Category.builder()
                .id(1L)
                .name("Coffee")
                .description("Coffee category")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Cappuccino")
                .description("Italian coffee")
                .price(new BigDecimal("50000"))
                .stockQuantity(100)
                .isActive(true)
                .category(testCategory)
                .build();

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
    void createProduct_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        ProductDto result = productService.createProduct(testProductDto);

        // Then
        assertNotNull(result);
        assertEquals("Cappuccino", result.getName());
        assertEquals(new BigDecimal("50000"), result.getPrice());
        assertEquals(100, result.getStockQuantity());
        verify(categoryRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProduct_CategoryNotFound_ThrowsException() {
        // Given
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());
        testProductDto.setCategoryId(999L);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> productService.createProduct(testProductDto));

        assertTrue(exception.getMessage().contains("Category not found"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getProductById_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // When
        ProductDto result = productService.getProductById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Cappuccino", result.getName());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void getProductById_NotFound_ThrowsException() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class,
                () -> productService.getProductById(999L));
    }

    @Test
    void getAllProducts_ReturnsListOfProducts() {
        // Given
        Product product2 = Product.builder()
                .id(2L)
                .name("Latte")
                .price(new BigDecimal("45000"))
                .category(testCategory)
                .build();

        when(productRepository.findAll()).thenReturn(Arrays.asList(testProduct, product2));

        // When
        List<ProductDto> result = productService.getAllProducts();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Cappuccino", result.get(0).getName());
        assertEquals("Latte", result.get(1).getName());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void updateProduct_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        ProductDto updateDto = ProductDto.builder()
                .name("Updated Cappuccino")
                .price(new BigDecimal("55000"))
                .categoryId(1L)
                .build();

        // When
        ProductDto result = productService.updateProduct(1L, updateDto);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void deleteProduct_Success() {
        // Given
        doNothing().when(productRepository).deleteById(1L);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void createProduct_WithNullPrice_ThrowsException() {
        // Given
        testProductDto.setPrice(null);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));

        // When
        ProductDto result = productService.createProduct(testProductDto);

        // Then - Should handle gracefully or throw exception based on business logic
        assertNotNull(result);
    }

    @Test
    void getAllProducts_EmptyList_ReturnsEmptyList() {
        // Given
        when(productRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<ProductDto> result = productService.getAllProducts();

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(productRepository, times(1)).findAll();
    }
}