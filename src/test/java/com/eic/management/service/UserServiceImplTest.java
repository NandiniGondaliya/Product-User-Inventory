package com.eic.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.eic.management.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;
	
	@InjectMocks
	private UserServiceImpl userService;
	
	private User user;
	
	@BeforeEach
	void setup() {
	    user = new User();
		user.setId(1L);
		user.setName("Nandini");
		user.setEmail("nandinigondaliya000@gmail.com");
		user.setPassword("123456");
		user.setRole("ADMIN");
	}
	
	@Test
	void testAddUSer() {
		when(userRepository.save(user)).thenReturn(user);
		
		User savedUser = userService.addUser(user);
		
		assertNotNull(savedUser);
		assertEquals("Nandini",savedUser.getName());
		assertEquals("123456", savedUser.getPassword());
		assertEquals("ADMIN", savedUser.getRole());
		assertEquals("nandinigondaliya000@gmail.com", savedUser.getEmail());
		
		verify(userRepository, times(1)).save(user);
	}
	
	@Test
	void testUpdateUser() {
		when(userRepository.save(user)).thenReturn(user);
		
		User updatedUser = userService.updateUser(1L, user);
		
		assertNotNull(updatedUser);
		assertEquals(1L, updatedUser.getId());
		
		verify(userRepository, times(1)).save(user);
		
	}
	
	@Test
	void testDeleteUser() {
		doNothing().when(userRepository).deleteById(1L);
		
		userService.deleteUser(1L);
		
		verify(userRepository, times(1)).deleteById(1L);;
	}
	
	@Test
	void testGetUserById() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		
		User foundUser = userService.getUserById(1L);
		
		assertNotNull(foundUser);
		assertEquals("Nandini", foundUser.getName());
		verify(userRepository, times(1)).findById(1L);
	}
	
	@Test
	void testGetAllUsers() {
		List<User> listOfUsers = Arrays.asList(user);
		
		when(userRepository.findAll()).thenReturn(listOfUsers);
		
		List<User> users = userService.getAllUsers();
		
		assertEquals(1,users.size());
		verify(userRepository, times(1)).findAll();	
	}
	
	@Test
	void testGetPaginatedUsers() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("email").ascending());
        Page<User> page = new PageImpl<>(List.of(user), pageable, 1);
		
        when(userRepository.findAll(pageable)).thenReturn(page);

        Page<User> result = userService.getPaginatedUsers(pageable);

        assertEquals(1, result.getTotalElements());
        verify(userRepository, times(1)).findAll(pageable);
    }
	
	@Test
	void testGetFilteredUsers_withValidFields() {
		Pageable pageable = PageRequest.of(0, 2, Sort.by("name").descending());
		Page<User> page = new PageImpl<>(List.of(user), pageable,1);
		
		when(userRepository.findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class))).
		thenReturn(page);
		
		Page<User> filteredUsers = userService.getFilteredUsers(
				"name", "nandinigondaliya000@gmail.com", "ADMIN",
				"name", "desc", 0, 2);
		assertNotNull(filteredUsers);
		assertEquals(1,filteredUsers.getTotalElements());
		assertEquals("Nandini", filteredUsers.getContent().get(0).getName());
		
		verify(userRepository, times(1)).findAll(Mockito.any(Specification.class), 
				Mockito.any(Pageable.class));
	}
	
	@Test
	void testGetFilteredUsers_withInvalidFields() {
		Pageable pageable = PageRequest.of(0, 2, Sort.by("id").ascending());
		
		Page<User> page = new PageImpl<>(List.of(user), pageable, 1);
		
		when(userRepository.findAll(Mockito.any(Specification.class),Mockito.any(Pageable.class))).thenReturn(page);
		
		Page<User> filteredUsers = userService.getFilteredUsers(
				null, null, null, "InvalidFields","asc", 0, 2);
		
		assertNotNull(filteredUsers);
		assertEquals(1, filteredUsers.getTotalElements());
		
		verify(userRepository, times(1)).findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class));
	}
	
}
