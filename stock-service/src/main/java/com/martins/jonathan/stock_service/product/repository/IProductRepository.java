package com.martins.jonathan.stock_service.product.repository;

import com.martins.jonathan.stock_service.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    Optional<Product> findByBarcode(String barcode);

    boolean existsByBarcode(String barcode);
}
