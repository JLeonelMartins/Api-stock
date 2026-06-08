package com.martins.jonathan.stock_service.movement.service;

import com.martins.jonathan.stock_service.movement.dto.StockMovementRequestDTO;
import com.martins.jonathan.stock_service.movement.dto.StockMovementResponseDTO;
import com.martins.jonathan.stock_service.movement.model.MovementType;
import com.martins.jonathan.stock_service.movement.model.StockMovement;
import com.martins.jonathan.stock_service.shared.exception.BusinessException;
import com.martins.jonathan.stock_service.shared.exception.ResourceNotFoundException;
import com.martins.jonathan.stock_service.movement.repository.IStockMovementRepository;
import com.martins.jonathan.stock_service.product.model.Product;
import com.martins.jonathan.stock_service.product.repository.IProductRepository;
import com.martins.jonathan.stock_service.shared.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockMovementService implements IStockMovementService {

    private final IStockMovementRepository stockMovementRepository;
    private final IProductRepository productRepository;

    @Autowired
    public StockMovementService(
            IStockMovementRepository stockMovementRepository,
            IProductRepository productRepository
    ) {
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public StockMovementResponseDTO registerMovement(StockMovementRequestDTO request) {

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + request.productId()));

        Integer currentStock = product.getCurrentStock();
        Integer newStock = calculateNewStock(currentStock, request.quantity(), request.movementType());

        product.setCurrentStock(newStock);
        Product updatedProduct = productRepository.save(product);

        StockMovement stockMovement = StockMovement.builder()
                .product(updatedProduct)
                .movementType(request.movementType())
                .quantity(request.quantity())
                .stockAfterMovement(newStock)
                .reason(request.reason())
                .build();

        StockMovement savedMovement = stockMovementRepository.save(stockMovement);

        return mapToResponse(savedMovement);
    }

    @Override
    public List<StockMovementResponseDTO> getAllMovements() {
        return stockMovementRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<StockMovementResponseDTO> getMovementsByProductId(Long productId) {
        return stockMovementRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Integer calculateNewStock(Integer currentStock, Integer quantity, MovementType movementType) {

        if (currentStock == null) {
            currentStock = 0;
        }

        return switch (movementType) {
            case ENTRADA -> currentStock + quantity;

            case SALIDA -> {
                if (currentStock < quantity) {
                    throw new BusinessException("No hay stock suficiente para realizar la salida");
                }

                yield currentStock - quantity;
            }

            case AJUSTE -> quantity;
        };
    }

    private StockMovementResponseDTO mapToResponse(StockMovement stockMovement) {
        return new StockMovementResponseDTO(
                stockMovement.getId(),
                stockMovement.getProduct().getId(),
                stockMovement.getProduct().getName(),
                stockMovement.getMovementType(),
                stockMovement.getQuantity(),
                stockMovement.getStockAfterMovement(),
                stockMovement.getReason(),
                stockMovement.getCreatedAt()
        );
    }
}