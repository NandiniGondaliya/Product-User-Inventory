package com.eic.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.eic.management.entity.Product;
import com.eic.management.entity.User;
import com.eic.management.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

	@Mock
	private ProductRepository productRepository;
	
	@InjectMocks
	private ProductServiceImpl productService;
	
	private Product product;
	
	@BeforeEach
	void setup() {
		product = new Product();
		product.setId(1L);
		product.setName("Mobile");
		product.setPrice(BigDecimal.valueOf(783229));
		product.setCreatedDate(LocalDateTime.now());
		
		User createdBy = new User();
	    createdBy.setId(100L);
	    createdBy.setName("Janki");
	    product.setCreatedBy(createdBy);
	}
	
	@Test
	void testAddAddProduct() {
		when(productRepository.save(product)).thenReturn(product);
		
		Product savedProduct = productService.addProduct(product);
		assertNotNull(savedProduct);
		assertEquals("Mobile", savedProduct.getName());
		assertEquals(BigDecimal.valueOf(783229), savedProduct.getPrice());
		assertNotNull(savedProduct.getCreatedDate());
		assertEquals("Janki", product.getCreatedBy().getName());
		verify(productRepository,times(1)).save(product);
	}
	
	@Test
	void testUpdateProduct() {
		when(productRepository.save(product)).thenReturn(product);
		
		Product updatedProduct = productService.updateProduct(1L, product);
		
		assertNotNull(updatedProduct);
		assertEquals(1L, updatedProduct.getId());
		verify(productRepository,times(1)).save(product);
	}
	
	@Test
	void testDeletedProduct() {
		doNothing().when(productRepository).deleteById(1L);
		
		productService.deleteProduct(1L);
		
		verify(productRepository, times(1)).deleteById(1L);
	}
	
	@Test
	void testGetProductById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        
        Product foundProduct = productService.getProductById(1L);
        
        assertNotNull(foundProduct);
        assertEquals("Mobile", foundProduct.getName());
        
        verify(productRepository, times(1)).findById(1L);
	}
	
	@Test
	void testGetAllProducts() {
		List<Product> listOfProducts = Arrays.asList(product);
		when(productRepository.findAll()).thenReturn(listOfProducts);
		
		List<Product> productList = productService.getAllProducts();
		
		assertEquals(1, productList.size());
		verify(productRepository, times(1)).findAll();
	}
	
	@Test
    void testGetEveryProducts() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("name").ascending());
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(pageable)).thenReturn(page);

        Page<Product> result = productService.getPaginatedProducts(pageable);

        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1)).findAll(pageable);
    }
	
	@Test
	void testgetFilteredProducts_WithValidFilters() {
	    Pageable pageable = PageRequest.of(0, 2, Sort.by("price").descending());
	    Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);
	    
	    when(productRepository.findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class)))
	            .thenReturn(page);

	    Page<Product> result = productService.getFilteredProducts(
	            "Mobile", BigDecimal.valueOf(2050), BigDecimal.valueOf(5220),
	            1L, "price", "desc", 0, 2);

	    assertNotNull(result);
	    assertEquals(1, result.getTotalElements());
	    assertEquals("Mobile", result.getContent().get(0).getName());
	    
	    verify(productRepository, times(1))
	            .findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class));
	}
	
	@Test
    void testGetFilteredProducts_InvalidSortFieldDefaultsToId() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("id").ascending());
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<Product> result = productService.getFilteredProducts(
                null, null, null, null, "invalidField", "asc", 0, 2);

        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1))
                .findAll(any(Specification.class), any(Pageable.class));
    }

}
