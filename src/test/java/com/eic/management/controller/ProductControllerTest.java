package com.eic.management.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.eic.management.entity.Product;
import com.eic.management.entity.User;
import com.eic.management.security.JwtUtils;
import com.eic.management.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {

	@Autowired
	private MockMvc mockMvc;
	
	@MockBean
	private ProductService productService;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@MockBean
    private JwtUtils jwtUtils;
	
	private Product product;
	private Product product2;
	
	@BeforeEach
	void setup() {
		product = new Product();
		product.setId(1L);
		product.setName("Mobile");
		product.setPrice(BigDecimal.valueOf(783229));
		product.setCreatedDate(LocalDateTime.now());
		
		User createdBy = new User();
	    createdBy.setId(1L);
	    createdBy.setName("Janki");
	    product.setCreatedBy(createdBy);
	    
		product2 = new Product();
        product2.setId(2L);
        product2.setName("Laptop");
        product2.setPrice(BigDecimal.valueOf(125000));
        product2.setCreatedDate(LocalDateTime.now());
        product2.setCreatedBy(createdBy);
		
	}
	
	@Test
	void testAddProduct() throws Exception{
		when(productService.addProduct(any(Product.class))).thenReturn(product);
		
		mockMvc.perform(post("/products")
		 	   .contentType(MediaType.APPLICATION_JSON)
		 	   .content(objectMapper.writeValueAsString(product)))
		       .andExpect(status().isOk())
		       .andExpect(jsonPath("$.id").value(1L))
		       .andExpect(jsonPath("$.name").value("Mobile"))
		       .andExpect(jsonPath("$.price").value(783229))
		       .andExpect(jsonPath("$.createdBy.id").value(1))
		       .andExpect(jsonPath("$.createdBy.name").value("Janki"));
		       	       
	}
	
	@Test
	void testUpdateProduct() throws Exception{
		product.setName("TV");
		when(productService.updateProduct(any(Long.class),any(Product.class))).thenReturn(product);
		mockMvc.perform(put("/products/{id}",1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(product)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.id").value(1L))
		.andExpect(jsonPath("$.name").value("TV"))
		.andExpect(jsonPath("$.price").value(783229))
		.andExpect(jsonPath("$.createdBy.id").value(1L));
		
	}
	
	@Test
	void testDeleteProduct() throws Exception{
		mockMvc.perform(delete("/products/{id}", 1L))
		.andExpect(status().isOk());
	}
	
	@Test
	void testGetProductById() throws Exception{
		when(productService.getProductById(any(Long.class))).thenReturn(product);
		mockMvc.perform(get("/products/{id}",1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(product)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.id").value(1L))
		.andExpect(jsonPath("$.name").value("Mobile"))
		.andExpect(jsonPath("$.price").value(783229))
        .andExpect(jsonPath("$.createdBy.id").value(1L));
		
	}
	
	@Test
    void testGetAllProducts() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of(product));

        mockMvc.perform(get("/products"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].name").value("Mobile"));
    }
	
	@Test
	void testGetPaginatedProducts() throws Exception{
		List<Product> listOfProducts = Arrays.asList(product,product2);
		Page<Product> productPage = new PageImpl<>(listOfProducts, PageRequest.of(0, 1), listOfProducts.size());
		
		when(productService.getPaginatedProducts(any(Pageable.class))).thenReturn(productPage);
		
		mockMvc.perform(get("/products/products")
				.param("page", String.valueOf(0))
				.param("size", String.valueOf(1)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.content[0].id").value(1))
		.andExpect(jsonPath("$.content[1].id").value(2))
		.andExpect(jsonPath("$.totalElements").value(2));
	}
	
	@Test
	void testGetFilteredProducts() throws Exception{
		List<Product> listOfProdicts = Arrays.asList(product, product2);
		Page<Product> productPage = new PageImpl<>(listOfProdicts, PageRequest.of(0, 2, Sort.by("name")), listOfProdicts.size());
		
		when(productService.getFilteredProducts(
				"Laptop", BigDecimal.valueOf(12999), 
				BigDecimal.valueOf(190009),1L, 
				"name", "desc", 0, 2)).thenReturn(productPage);
		
//		when(productService.getFilteredProducts(
//                anyString(),
//                any(BigDecimal.class),
//                any(BigDecimal.class),
//                nullable(Long.class),
//                anyString(),
//                anyString(),
//                anyInt(),
//                anyInt()))
//                .thenReturn(productPage);
		
		mockMvc.perform(get("/products/filterproducts")
				.param("page", String.valueOf(0))
				.param("size", String.valueOf(2))
				.param("sortBy", "name")
				.param("sortDir", "desc")
				.param("name", "Laptop")
				.param("minPrice", String.valueOf(12999))
				.param("maxPrice", String.valueOf(190009))
				.param("createdBy", "1"))
		        .andDo(print()) 
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.content[0].name").value("Mobile"))
		.andExpect(jsonPath("$.content[1].name").value("Laptop"))
		.andExpect(jsonPath("$.totalElements").value(2));	
	}
	
}
	
	
	

