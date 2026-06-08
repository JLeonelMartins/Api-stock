package com.martins.jonathan.stock_service.movement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.martins.jonathan.stock_service.movement.dto.StockMovementRequestDTO;
import com.martins.jonathan.stock_service.movement.dto.StockMovementResponseDTO;
import com.martins.jonathan.stock_service.movement.service.IStockMovementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Movimientos de stock", description = "Operaciones para registrar entradas, salidas y ajustes de mercadería")
@RestController
@RequestMapping("/movements")
public class StockMovementController {

    private final IStockMovementService stockMovementService;

    @Autowired
    public StockMovementController(IStockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @Operation(
            summary = "Registrar movimiento de stock",
            description = "Permite registrar una entrada, salida o ajuste de stock para un producto"
    )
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