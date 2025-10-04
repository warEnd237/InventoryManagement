package com.project.inventorymanagement.service;

import com.project.inventorymanagement.dto.CreateProductDto;
import com.project.inventorymanagement.dto.ProductResponseDto;
import com.project.inventorymanagement.dto.UpdateProductDto;
import com.project.inventorymanagement.entity.Product;
import com.project.inventorymanagement.exception.ProductNotFoundException;
import com.project.inventorymanagement.mapper.ProductMapper;
import com.project.inventorymanagement.repository.ProductRepository;
import com.project.inventorymanagement.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private ProductResponseDto productResponseDto;
    private CreateProductDto createProductDto;
    private UpdateProductDto updateProductDto;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        productResponseDto = ProductResponseDto.builder()
                .id(1L)
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .lowStock(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createProductDto = CreateProductDto.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build();

        updateProductDto = UpdateProductDto.builder()
                .name("Updated Laptop")
                .price(new BigDecimal("1199.99"))
                .quantity(8)
                .build();
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        // Given
        when(productMapper.toEntity(createProductDto)).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(productResponseDto);

        // When
        ProductResponseDto result = productService.createProduct(createProductDto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getPrice()).isEqualByComparingTo(new BigDecimal("1299.99"));
        assertThat(result.getQuantity()).isEqualTo(10);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(productMapper, times(1)).toEntity(createProductDto);
        verify(productMapper, times(1)).toDto(product);
    }

    @Test
    @DisplayName("Should get product by ID successfully")
    void shouldGetProductByIdSuccessfully() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(productResponseDto);

        // When
        ProductResponseDto result = productService.getProductById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(productRepository, times(1)).findById(1L);
        verify(productMapper, times(1)).toDto(product);
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void shouldThrowExceptionWhenProductNotFound() {
        // Given
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("Product with id 999 not found");
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should get all products successfully")
    void shouldGetAllProductsSuccessfully() {
        // Given
        Product product2 = Product.builder()
                .id(2L)
                .name("Mouse")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .build();

        ProductResponseDto productResponseDto2 = ProductResponseDto.builder()
                .id(2L)
                .name("Mouse")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .lowStock(false)
                .build();

        when(productRepository.findAll()).thenReturn(Arrays.asList(product, product2));
        when(productMapper.toDto(product)).thenReturn(productResponseDto);
        when(productMapper.toDto(product2)).thenReturn(productResponseDto2);

        // When
        List<ProductResponseDto> result = productService.getAllProducts();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        verify(productRepository, times(1)).findAll();
        verify(productMapper, times(2)).toDto(any(Product.class));
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        doNothing().when(productMapper).updateEntity(product, updateProductDto);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(productResponseDto);

        // When
        ProductResponseDto result = productService.updateProduct(1L, updateProductDto);

        // Then
        assertThat(result).isNotNull();
        verify(productRepository, times(1)).findById(1L);
        verify(productMapper, times(1)).updateEntity(product, updateProductDto);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        doNothing().when(productRepository).delete(product);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    @DisplayName("Should get low stock products successfully")
    void shouldGetLowStockProductsSuccessfully() {
        // Given
        Product lowStockProduct = Product.builder()
                .id(3L)
                .name("Keyboard")
                .price(new BigDecimal("49.99"))
                .quantity(3)
                .build();

        ProductResponseDto lowStockDto = ProductResponseDto.builder()
                .id(3L)
                .name("Keyboard")
                .price(new BigDecimal("49.99"))
                .quantity(3)
                .lowStock(true)
                .build();

        when(productRepository.findByQuantityLessThan(5)).thenReturn(List.of(lowStockProduct));
        when(productMapper.toDto(lowStockProduct)).thenReturn(lowStockDto);

        // When
        List<ProductResponseDto> result = productService.getLowStockProducts();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).isLowStock()).isTrue();
        verify(productRepository, times(1)).findByQuantityLessThan(5);
    }
}
