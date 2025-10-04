package com.project.inventorymanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Product response object")
public class ProductResponseDto {

    @Schema(description = "Product ID", example = "1")
    private Long id;

    @Schema(description = "Name of the product", example = "Laptop Dell XPS 15")
    private String name;

    @Schema(description = "Price of the product", example = "1299.99")
    private BigDecimal price;

    @Schema(description = "Quantity in stock", example = "50")
    private Integer quantity;

    @Schema(description = "Indicates if the product has low stock (less than 5 units)", example = "false")
    private boolean lowStock;

    @Schema(description = "Product creation timestamp", example = "2025-10-04T05:46:43")
    private LocalDateTime createdAt;

    @Schema(description = "Product last update timestamp", example = "2025-10-04T05:46:43")
    private LocalDateTime updatedAt;
}
