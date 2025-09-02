package com.eic.management.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eic.management.entity.Product;

public interface ProductService {

	Product addProduct(Product product);
	Product updateProduct(Long id, Product product);
	void deleteProduct(Long id);
	Product getProductById(Long id);
	List<Product> getAllProducts();
	
	Page<Product> getPaginatedProducts(Pageable pageable);
	
	Page<Product> getFilteredProducts(String name, BigDecimal minPrice, BigDecimal maxPrice, Long createdBy,
									  String sortBy, String sortDir, int page, int size);
}
