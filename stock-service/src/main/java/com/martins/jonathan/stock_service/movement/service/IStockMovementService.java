package com.martins.jonathan.stock_service.movement.service;

import com.martins.jonathan.stock_service.movement.dto.StockMovementRequestDTO;
import com.martins.jonathan.stock_service.movement.dto.StockMovementResponseDTO;

import java.util.List;

public interface IStockMovementService {

    StockMovementResponseDTO registerMovement(StockMovementRequestDTO request);

    List<StockMovementResponseDTO> getAllMovements();

    List<StockMovementResponseDTO> getMovementsByProductId(Long productId);
}