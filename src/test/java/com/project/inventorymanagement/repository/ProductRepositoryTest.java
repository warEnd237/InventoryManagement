package com.project.inventorymanagement.repository;

import com.project.inventorymanagement.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("ProductRepository Integration Tests")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    private Product product1;
    private Product product2;
    private Product lowStockProduct;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();

        product1 = Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build();

        product2 = Product.builder()
                .name("Mouse")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .build();

        lowStockProduct = Product.builder()
                .name("Keyboard")
                .price(new BigDecimal("49.99"))
                .quantity(3)
                .build();
    }

    @Test
    @DisplayName("Should save product successfully")
    void shouldSaveProductSuccessfully() {
        // When
        Product savedProduct = productRepository.save(product1);

        // Then
        assertThat(savedProduct).isNotNull();
        assertThat(savedProduct.getId()).isNotNull();
        assertThat(savedProduct.getName()).isEqualTo("Laptop");
        assertThat(savedProduct.getPrice()).isEqualByComparingTo(new BigDecimal("1299.99"));
        assertThat(savedProduct.getQuantity()).isEqualTo(10);
        assertThat(savedProduct.getCreatedAt()).isNotNull();
        assertThat(savedProduct.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should find product by ID")
    void shouldFindProductById() {
        // Given
        Product savedProduct = productRepository.save(product1);

        // When
        Optional<Product> foundProduct = productRepository.findById(savedProduct.getId());

        // Then
        assertThat(foundProduct).isPresent();
        assertThat(foundProduct.get().getName()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("Should return empty when product not found by ID")
    void shouldReturnEmptyWhenProductNotFoundById() {
        // When
        Optional<Product> foundProduct = productRepository.findById(999L);

        // Then
        assertThat(foundProduct).isEmpty();
    }

    @Test
    @DisplayName("Should find all products")
    void shouldFindAllProducts() {
        // Given
        productRepository.save(product1);
        productRepository.save(product2);

        // When
        List<Product> products = productRepository.findAll();

        // Then
        assertThat(products).hasSize(2);
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() {
        // Given
        Product savedProduct = productRepository.save(product1);
        savedProduct.setName("Updated Laptop");
        savedProduct.setPrice(new BigDecimal("1199.99"));

        // When
        Product updatedProduct = productRepository.save(savedProduct);

        // Then
        assertThat(updatedProduct.getName()).isEqualTo("Updated Laptop");
        assertThat(updatedProduct.getPrice()).isEqualByComparingTo(new BigDecimal("1199.99"));
        assertThat(updatedProduct.getUpdatedAt()).isAfter(updatedProduct.getCreatedAt());
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() {
        // Given
        Product savedProduct = productRepository.save(product1);

        // When
        productRepository.delete(savedProduct);

        // Then
        Optional<Product> deletedProduct = productRepository.findById(savedProduct.getId());
        assertThat(deletedProduct).isEmpty();
    }

    @Test
    @DisplayName("Should find products with low stock (quantity less than threshold)")
    void shouldFindProductsWithLowStock() {
        // Given
        productRepository.save(product1);
        productRepository.save(product2);
        productRepository.save(lowStockProduct);

        // When
        List<Product> lowStockProducts = productRepository.findByQuantityLessThan(5);

        // Then
        assertThat(lowStockProducts).hasSize(1);
        assertThat(lowStockProducts.get(0).getName()).isEqualTo("Keyboard");
        assertThat(lowStockProducts.get(0).getQuantity()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should return empty list when no low stock products")
    void shouldReturnEmptyListWhenNoLowStockProducts() {
        // Given
        productRepository.save(product1);
        productRepository.save(product2);

        // When
        List<Product> lowStockProducts = productRepository.findByQuantityLessThan(5);

        // Then
        assertThat(lowStockProducts).isEmpty();
    }

    @Test
    @DisplayName("Should verify low stock method on entity")
    void shouldVerifyLowStockMethodOnEntity() {
        // Given
        Product savedLowStock = productRepository.save(lowStockProduct);
        Product savedNormalStock = productRepository.save(product1);

        // When & Then
        assertThat(savedLowStock.isLowStock()).isTrue();
        assertThat(savedNormalStock.isLowStock()).isFalse();
    }
}
