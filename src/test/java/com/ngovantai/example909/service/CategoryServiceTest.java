package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.CategoryDto;
import com.ngovantai.example909.entity.Category;
import com.ngovantai.example909.repository.CategoryRepository;
import com.ngovantai.example909.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

        @Mock
        private CategoryRepository categoryRepository;

        @InjectMocks
        private CategoryServiceImpl categoryService;

        private Category testCategory;
        private CategoryDto testCategoryDto;

        @BeforeEach
        void setUp() {
                testCategory = Category.builder()
                                .id(1L)
                                .name("Coffee")
                                .description("Coffee beverages")
                                .imageUrl("http://example.com/coffee.jpg")
                                .build();

                testCategoryDto = CategoryDto.builder()
                                .id(1L)
                                .name("Coffee")
                                .description("Coffee beverages")
                                .imageUrl("http://example.com/coffee.jpg")
                                .build();
        }

        @Test
        void createCategory_Success() {
                // Given
                when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

                // When
                CategoryDto result = categoryService.createCategory(testCategoryDto);

                // Then
                assertNotNull(result);
                assertEquals("Coffee", result.getName());
                assertEquals("Coffee beverages", result.getDescription());
                verify(categoryRepository, times(1)).save(any(Category.class));
        }

        @Test
        void getAllCategories_ReturnsListOfCategories() {
                // Given
                Category category2 = Category.builder()
                                .id(2L)
                                .name("Tea")
                                .description("Tea beverages")
                                .build();

                when(categoryRepository.findAll())
                                .thenReturn(Arrays.asList(testCategory, category2));

                // When
                List<CategoryDto> result = categoryService.getAllCategories();

                // Then
                assertNotNull(result);
                assertEquals(2, result.size());
                assertEquals("Coffee", result.get(0).getName());
                assertEquals("Tea", result.get(1).getName());
                verify(categoryRepository, times(1)).findAll();
        }

        @Test
        void getCategoryById_Success() {
                // Given
                when(categoryRepository.findById(1L))
                                .thenReturn(Optional.of(testCategory));

                // When
                CategoryDto result = categoryService.getCategoryById(1L);

                // Then
                assertNotNull(result);
                assertEquals(1L, result.getId());
                assertEquals("Coffee", result.getName());
                verify(categoryRepository, times(1)).findById(1L);
        }

        @Test
        void getCategoryById_NotFound_ThrowsException() {
                // Given
                when(categoryRepository.findById(999L))
                                .thenReturn(Optional.empty());

                // When & Then
                RuntimeException exception = assertThrows(RuntimeException.class,
                                () -> categoryService.getCategoryById(999L));

                assertTrue(exception.getMessage().contains("Category not found"));
        }

        @Test
        void updateCategory_Success() {
                // Given
                when(categoryRepository.findById(1L))
                                .thenReturn(Optional.of(testCategory));
                when(categoryRepository.save(any(Category.class)))
                                .thenReturn(testCategory);

                CategoryDto updateDto = CategoryDto.builder()
                                .name("Updated Coffee")
                                .description("Updated description")
                                .imageUrl("http://example.com/new.jpg")
                                .build();

                // When
                CategoryDto result = categoryService.updateCategory(1L, updateDto);

                // Then
                assertNotNull(result);
                verify(categoryRepository, times(1)).findById(1L);
                verify(categoryRepository, times(1)).save(any(Category.class));
        }

        @Test
        void updateCategory_NotFound_ThrowsException() {
                // Given
                when(categoryRepository.findById(999L))
                                .thenReturn(Optional.empty());

                CategoryDto updateDto = CategoryDto.builder()
                                .name("Updated")
                                .build();

                // When & Then
                assertThrows(RuntimeException.class,
                                () -> categoryService.updateCategory(999L, updateDto));

                verify(categoryRepository, never()).save(any(Category.class));
        }

        @Test
        void deleteCategory_Success() {
                // Given
                doNothing().when(categoryRepository).deleteById(1L);

                // When
                categoryService.deleteCategory(1L);

                // Then
                verify(categoryRepository, times(1)).deleteById(1L);
        }

        @Test
        void getAllCategories_EmptyList_ReturnsEmptyList() {
                // Given
                when(categoryRepository.findAll()).thenReturn(Arrays.asList());

                // When
                List<CategoryDto> result = categoryService.getAllCategories();

                // Then
                assertNotNull(result);
                assertEquals(0, result.size());
        }

        @Test
        void createCategory_WithNullDescription_Success() {
                // Given
                CategoryDto dtoWithoutDesc = CategoryDto.builder()
                                .name("Snacks")
                                .imageUrl("http://example.com/snacks.jpg")
                                .build();

                Category categoryWithoutDesc = Category.builder()
                                .id(3L)
                                .name("Snacks")
                                .imageUrl("http://example.com/snacks.jpg")
                                .build();

                when(categoryRepository.save(any(Category.class)))
                                .thenReturn(categoryWithoutDesc);

                // When
                CategoryDto result = categoryService.createCategory(dtoWithoutDesc);

                // Then
                assertNotNull(result);
                assertEquals("Snacks", result.getName());
                assertNull(result.getDescription());
        }
}