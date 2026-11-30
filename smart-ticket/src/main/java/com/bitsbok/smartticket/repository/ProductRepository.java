package com.bitsbok.smartticket.repository;

import com.bitsbok.smartticket.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Truy cập danh mục sản phẩm.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
