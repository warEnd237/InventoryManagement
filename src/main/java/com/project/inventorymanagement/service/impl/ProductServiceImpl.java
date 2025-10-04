package com.project.inventorymanagement.service.impl;

import com.project.inventorymanagement.dto.CreateProductDto;
import com.project.inventorymanagement.dto.ProductResponseDto;
import com.project.inventorymanagement.dto.UpdateProductDto;
import com.project.inventorymanagement.entity.Product;
import com.project.inventorymanagement.exception.ProductNotFoundException;
import com.project.inventorymanagement.mapper.ProductMapper;
import com.project.inventorymanagement.repository.ProductRepository;
import com.project.inventorymanagement.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponseDto createProduct(CreateProductDto createProductDto) {
        Product product = productMapper.toEntity(createProductDto);
        Product savedProduct = productRepository.save(product);
        return productMapper.toDto(savedProduct);
    }

    @Override
    public ProductResponseDto getProductById(Long id) {
        Product product = findProductById(id);
        return productMapper.toDto(product);
    }

    @Override
    public List<ProductResponseDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponseDto updateProduct(Long id, UpdateProductDto updateProductDto) {
        Product product = findProductById(id);
        productMapper.updateEntity(product, updateProductDto);
        Product updatedProduct = productRepository.save(product);
        return productMapper.toDto(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProductById(id);
        productRepository.delete(product);
    }

    @Override
    public List<ProductResponseDto> getLowStockProducts() {
        return productRepository.findByQuantityLessThan(LOW_STOCK_THRESHOLD)
                .stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    private Product findProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
