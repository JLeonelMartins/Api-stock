package com.martins.jonathan.stock_service.movement.controller;

import com.martins.jonathan.stock_service.movement.dto.StockMovementRequestDTO;
import com.martins.jonathan.stock_service.movement.dto.StockMovementResponseDTO;
import com.martins.jonathan.stock_service.movement.service.IStockMovementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movements")
public class StockMovementController {

    private final IStockMovementService stockMovementService;

    @Autowired
    public StockMovementController(IStockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping
    public ResponseEntity<StockMovementResponseDTO> registerMovement(
            @Valid @RequestBody StockMovementRequestDTO request
    ) {
        StockMovementResponseDTO response = stockMovementService.registerMovement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<StockMovementResponseDTO>> getAllMovements() {
        List<StockMovementResponseDTO> response = stockMovementService.getAllMovements();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<StockMovementResponseDTO>> getMovementsByProductId(
            @PathVariable Long productId
    ) {
        List<StockMovementResponseDTO> response = stockMovementService.getMovementsByProductId(productId);
        return ResponseEntity.ok(response);
    }
}