package com.eic.management.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.eic.management.entity.User;

public interface UserService {

	User addUser(User user);
	User updateUser(Long id, User user);
	void deleteUser(Long id);
	User getUserById(Long id);
	List<User> getAllUsers();
	
	Page<User> getPaginatedUsers(Pageable pageable);
	
	Page<User> getFilteredUsers(String name,String email, String role, String sortBy, String sortDir, int page, int size);
}
