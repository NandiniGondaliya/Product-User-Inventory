package com.eic.management.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.eic.management.entity.Product;
import com.eic.management.repository.ProductRepository;
import com.eic.management.specification.ProductSpecification;

@Service
public class ProductServiceImpl implements ProductService{
	
	@Autowired
	private ProductRepository productRepository;

	@Override
	public Product addProduct(Product product) {
		return productRepository.save(product);
	}

	@Override
	public Product updateProduct(Long id, Product product) {
		product.setId(id);
		return productRepository.save(product);
	}

	@Override
	public void deleteProduct(Long id) {
		productRepository.deleteById(id);
		
	}

	@Override
	public Product getProductById(Long id) {
		return productRepository.findById(id).orElseThrow();
	}

	@Override
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	@Override
	public Page<Product> getPaginatedProducts(Pageable pageable) {
		return productRepository.findAll(pageable);
	}

	@Override
	public Page<Product> getFilteredProducts(String name, BigDecimal minPrice, BigDecimal maxPrice, 
			    							 Long createdBy,String sortBy, String sortDir, int page, int size) {
		Specification<Product> specification = Specification
				.where(ProductSpecification.hasName(name))
				.and(ProductSpecification.hasMinPrice(minPrice))
				.and(ProductSpecification.hasMaxPrice(maxPrice))
				.and(ProductSpecification.hasCreatedBy(createdBy));
			
		List<String> allowedSortFields = List.of("id","name","price","createdBy");
		if(sortBy==null || !allowedSortFields.contains(sortBy)) {
			sortBy = "id";
		}
		
		Sort sort = "desc".equalsIgnoreCase(sortDir)
				? Sort.by(sortBy).descending()
				: Sort.by(sortBy).ascending();
		
		Pageable pageable = PageRequest.of(page, size,sort);
		return productRepository.findAll(specification, pageable);
	}

}
