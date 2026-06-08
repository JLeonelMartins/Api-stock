package com.martins.jonathan.stock_service.movement.dto;

import com.martins.jonathan.stock_service.movement.model.MovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockMovementRequestDTO(

        @NotNull(message = "El ID del producto es obligatorio")
        Long productId,

        @NotNull(message = "El tipo de movimiento es obligatorio")
        MovementType movementType,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a cero")
        Integer quantity,

        String reason

) {
}