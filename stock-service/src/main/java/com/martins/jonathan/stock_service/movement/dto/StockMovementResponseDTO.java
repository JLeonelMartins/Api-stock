package com.martins.jonathan.stock_service.movement.dto;

import com.martins.jonathan.stock_service.movement.model.MovementType;

import java.time.LocalDateTime;

public record StockMovementResponseDTO(
        Long id,
        Long productId,
        String productName,
        MovementType movementType,
        Integer quantity,
        Integer stockAfterMovement,
        String reason,
        LocalDateTime createdAt
) {
}