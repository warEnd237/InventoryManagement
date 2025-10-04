package com.project.inventorymanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.inventorymanagement.dto.CreateProductDto;
import com.project.inventorymanagement.dto.UpdateProductDto;
import com.project.inventorymanagement.entity.Product;
import com.project.inventorymanagement.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ProductController E2E Tests")
class ProductControllerE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() throws Exception {
        // Given
        CreateProductDto createDto = CreateProductDto.builder()
                .name("Laptop Dell XPS 15")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Laptop Dell XPS 15"))
                .andExpect(jsonPath("$.price").value(1299.99))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.lowStock").value(false))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    @DisplayName("Should return validation error when creating product with invalid data")
    void shouldReturnValidationErrorWhenCreatingProductWithInvalidData() throws Exception {
        // Given
        CreateProductDto invalidDto = CreateProductDto.builder()
                .name("A") // Too short
                .price(new BigDecimal("-10.00")) // Negative price
                .quantity(-5) // Negative quantity
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    @DisplayName("Should get product by ID successfully")
    void shouldGetProductByIdSuccessfully() throws Exception {
        // Given
        Product product = productRepository.save(Product.builder()
                .name("Mouse")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .build());

        // When & Then
        mockMvc.perform(get("/api/v1/products/{id}", product.getId()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value("Mouse"))
                .andExpect(jsonPath("$.price").value(29.99))
                .andExpect(jsonPath("$.quantity").value(50));
    }

    @Test
    @DisplayName("Should return 404 when product not found")
    void shouldReturn404WhenProductNotFound() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/products/{id}", 999L))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product with id 999 not found"));
    }

    @Test
    @DisplayName("Should get all products successfully")
    void shouldGetAllProductsSuccessfully() throws Exception {
        // Given
        productRepository.save(Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build());

        productRepository.save(Product.builder()
                .name("Mouse")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .build());

        // When & Then
        mockMvc.perform(get("/api/v1/products"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Mouse"));
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() throws Exception {
        // Given
        Product product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build());

        UpdateProductDto updateDto = UpdateProductDto.builder()
                .name("Updated Laptop")
                .price(new BigDecimal("1199.99"))
                .quantity(8)
                .build();

        // When & Then
        mockMvc.perform(put("/api/v1/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value("Updated Laptop"))
                .andExpect(jsonPath("$.price").value(1199.99))
                .andExpect(jsonPath("$.quantity").value(8));
    }

    @Test
    @DisplayName("Should partially update product successfully")
    void shouldPartiallyUpdateProductSuccessfully() throws Exception {
        // Given
        Product product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build());

        UpdateProductDto updateDto = UpdateProductDto.builder()
                .quantity(5)
                .build();

        // When & Then
        mockMvc.perform(put("/api/v1/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1299.99))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() throws Exception {
        // Given
        Product product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build());

        // When & Then
        mockMvc.perform(delete("/api/v1/products/{id}", product.getId()))
                .andDo(print())
                .andExpect(status().isNoContent());

        // Verify deletion
        mockMvc.perform(get("/api/v1/products/{id}", product.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get low stock products successfully")
    void shouldGetLowStockProductsSuccessfully() throws Exception {
        // Given
        productRepository.save(Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build());

        productRepository.save(Product.builder()
                .name("Keyboard")
                .price(new BigDecimal("49.99"))
                .quantity(3)
                .build());

        productRepository.save(Product.builder()
                .name("Monitor")
                .price(new BigDecimal("299.99"))
                .quantity(2)
                .build());

        // When & Then
        mockMvc.perform(get("/api/v1/products/low-stock"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].quantity").value(lessThan(5)))
                .andExpect(jsonPath("$[1].quantity").value(lessThan(5)))
                .andExpect(jsonPath("$[0].lowStock").value(true))
                .andExpect(jsonPath("$[1].lowStock").value(true));
    }

    @Test
    @DisplayName("Should return empty list when no low stock products")
    void shouldReturnEmptyListWhenNoLowStockProducts() throws Exception {
        // Given
        productRepository.save(Product.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build());

        productRepository.save(Product.builder()
                .name("Mouse")
                .price(new BigDecimal("29.99"))
                .quantity(50)
                .build());

        // When & Then
        mockMvc.perform(get("/api/v1/products/low-stock"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Should complete full CRUD lifecycle")
    void shouldCompleteFullCRUDLifecycle() throws Exception {
        // 1. Create
        CreateProductDto createDto = CreateProductDto.builder()
                .name("Laptop")
                .price(new BigDecimal("1299.99"))
                .quantity(10)
                .build();

        String createResponse = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long productId = objectMapper.readTree(createResponse).get("id").asLong();

        // 2. Read
        mockMvc.perform(get("/api/v1/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"));

        // 3. Update
        UpdateProductDto updateDto = UpdateProductDto.builder()
                .price(new BigDecimal("1199.99"))
                .build();

        mockMvc.perform(put("/api/v1/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(1199.99));

        // 4. Delete
        mockMvc.perform(delete("/api/v1/products/{id}", productId))
                .andExpect(status().isNoContent());

        // 5. Verify deletion
        mockMvc.perform(get("/api/v1/products/{id}", productId))
                .andExpect(status().isNotFound());
    }
}
