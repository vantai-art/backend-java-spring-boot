package com.ngovantai.example909.repository;

import com.ngovantai.example909.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
