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

import com.eic.management.entity.User;
import com.eic.management.security.JwtUtils;
import com.eic.management.service.UserServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;
	
	@MockBean
	private UserServiceImpl userService;
	@MockBean
	private JwtUtils jwtUtils;
	
	private User user;
	private User user2;
	
	@BeforeEach
	void setup() {
		user = new User();
		user.setId(1L);
		user.setName("Lily");
		user.setEmail("lily1212@gmail.com");
		user.setPassword("Lily@123");
		user.setRole("USER");
		
		user2 = new User();
		user2.setId(2L);
		user2.setName("Juli");
		user2.setEmail("juli1212@gmail.com");
		user2.setPassword("Juli@123");
		user2.setRole("USER");
	}
	
	@Test
	void testAddUser() throws Exception{
		when(userService.addUser(any(User.class))).thenReturn(user);
		mockMvc.perform(post("/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.id").value(1L))
		.andExpect(jsonPath("$.name").value("Lily"))
		.andExpect(jsonPath("$.email").value("lily1212@gmail.com"))
		.andExpect(jsonPath("$.role").value("USER"));	
	}
	
	@Test
	void testUpdateUser() throws Exception{
		user2.setName("Kavya");
		user2.setEmail("kavya1212@gmail.com");
		when(userService.updateUser(any(Long.class), any(User.class))).thenReturn(user2);
		
		mockMvc.perform(put("/users/{id}",2L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user2)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.id").value(2L))
		.andExpect(jsonPath("$.name").value("Kavya"))
		.andExpect(jsonPath("$.email").value("kavya1212@gmail.com"))
		.andExpect(jsonPath("$.role").value("USER"));
	}
	
	@Test
	void testDeleteUser() throws Exception{
		mockMvc.perform(delete("/users/{id}",1L))
		.andExpect(status().isOk());
	}
	
	@Test
	void testGetUserById() throws Exception{
		when(userService.getUserById(any(Long.class))).thenReturn(user);
		mockMvc.perform(get("/users/{id}",1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.id").value(1L))
		.andExpect(jsonPath("$.name").value("Lily"))
		.andExpect(jsonPath("$.email").value("lily1212@gmail.com"))
		.andExpect(jsonPath("$.role").value("USER"));
	}
	
	@Test
    void testGetAllUsers() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/users"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].name").value("Lily"));
    } 
	
	@Test
	void testGetPaginatedProducts() throws Exception{
		List<User> listOfUsers = Arrays.asList(user,user2);
		Page<User> userPage = new PageImpl<>(listOfUsers, PageRequest.of(0, 1), listOfUsers.size());
		
		when(userService.getPaginatedUsers(any(Pageable.class))).thenReturn(userPage);
		
		mockMvc.perform(get("/users/users")
				.param("page", String.valueOf(0))
				.param("size", String.valueOf(1)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.content[0].id").value(1))
		.andExpect(jsonPath("$.content[1].id").value(2))
		.andExpect(jsonPath("$.totalElements").value(2));
	}
	
	@Test
	void testGetFilteredProducts() throws Exception{
		List<User> listOfUsers = Arrays.asList(user, user2);
		Page<User> userPage = new PageImpl<>(listOfUsers, PageRequest.of(0, 2, Sort.by("name")), listOfUsers.size());
		
		when(userService.getFilteredUsers(
				"Lily","lily1212@gmail.com","USER","name","desc",0,2)).thenReturn(userPage);

		mockMvc.perform(get("/users/filteredUsers")
				.param("page", String.valueOf(0))
				.param("size", String.valueOf(2))
				.param("sortBy", "name")
				.param("sortDir", "desc")
				.param("name", "Lily")
				.param("email", "lily1212@gmail.com")
				.param("role", "USER"))
		        .andDo(print()) 
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.content[0].name").value("Lily"))
		.andExpect(jsonPath("$.content[1].name").value("Juli"))
		.andExpect(jsonPath("$.totalElements").value(2));	
	}
}
