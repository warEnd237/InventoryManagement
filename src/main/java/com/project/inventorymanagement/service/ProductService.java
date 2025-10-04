package com.project.inventorymanagement.service;

import com.project.inventorymanagement.dto.CreateProductDto;
import com.project.inventorymanagement.dto.ProductResponseDto;
import com.project.inventorymanagement.dto.UpdateProductDto;

import java.util.List;

public interface ProductService {

    ProductResponseDto createProduct(CreateProductDto createProductDto);

    ProductResponseDto getProductById(Long id);

    List<ProductResponseDto> getAllProducts();

    ProductResponseDto updateProduct(Long id, UpdateProductDto updateProductDto);

    void deleteProduct(Long id);

    List<ProductResponseDto> getLowStockProducts();
}
