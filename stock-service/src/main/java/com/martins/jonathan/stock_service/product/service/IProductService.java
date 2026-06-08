package com.martins.jonathan.stock_service.product.service;

import com.martins.jonathan.stock_service.product.dto.ProductRequestDTO;
import com.martins.jonathan.stock_service.product.dto.ProductResponseDTO;

import java.util.List;

public interface IProductService {

    ProductResponseDTO createProduct(ProductRequestDTO request);

    List<ProductResponseDTO> getAllProducts();

    List<ProductResponseDTO> getActiveProducts();

    ProductResponseDTO getProductById(Long id);

    ProductResponseDTO updateProduct(Long id, ProductRequestDTO request);

    void deactivateProduct(Long id);
}
