package com.martins.jonathan.stock_service.product.service;


import com.martins.jonathan.stock_service.product.dto.ProductRequestDTO;
import com.martins.jonathan.stock_service.product.dto.ProductResponseDTO;
import com.martins.jonathan.stock_service.product.model.Product;
import com.martins.jonathan.stock_service.product.repository.IProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService implements IProductService {

    @Autowired
    private IProductRepository productRepository;

    @Autowired
    public ProductService(IProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO request) {

        if (request.barcode() != null && !request.barcode().isBlank()) {
            boolean barcodeExists = productRepository.existsByBarcode(request.barcode());

            if (barcodeExists) {
                throw new RuntimeException("Ya existe un producto con ese código de barras");
            }
        }

        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .barcode(request.barcode())
                .price(request.price())
                .currentStock(0)
                .minimumStock(request.minimumStock() != null ? request.minimumStock() : 0)
                .active(true)
                .build();

        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }

    @Override
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductResponseDTO> getActiveProducts() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ProductResponseDTO getProductById(Long id) {
        Product product = findProductEntityById(id);
        return mapToResponse(product);
    }

    @Override
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {

        Product product = findProductEntityById(id);

        if (request.barcode() != null && !request.barcode().isBlank()) {
            productRepository.findByBarcode(request.barcode())
                    .filter(existingProduct -> !existingProduct.getId().equals(id))
                    .ifPresent(existingProduct -> {
                        throw new RuntimeException("Ya existe otro producto con ese código de barras");
                    });
        }

        product.setName(request.name());
        product.setDescription(request.description());
        product.setBarcode(request.barcode());
        product.setPrice(request.price());
        product.setMinimumStock(request.minimumStock() != null ? request.minimumStock() : 0);

        Product updatedProduct = productRepository.save(product);

        return mapToResponse(updatedProduct);
    }

    @Override
    public void deactivateProduct(Long id) {
        Product product = findProductEntityById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    private Product findProductEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
    }

    private ProductResponseDTO mapToResponse(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getBarcode(),
                product.getPrice(),
                product.getCurrentStock(),
                product.getMinimumStock(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
