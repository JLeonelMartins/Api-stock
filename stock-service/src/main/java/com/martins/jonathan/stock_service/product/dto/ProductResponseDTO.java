package com.martins.jonathan.stock_service.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        String barcode,
        BigDecimal price,
        Integer currentStock,
        Integer minimumStock,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}