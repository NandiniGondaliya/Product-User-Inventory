package com.eic.management.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.eic.management.entity.User;
import com.eic.management.repository.UserRepository;
import com.eic.management.specification.UserSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public User addUser(User user) {
		return userRepository.save(user);
	}

	@Override
	public User updateUser(Long id, User user) {
		user.setId(id);
		return userRepository.save(user);
	}

	@Override
	public void deleteUser(Long id) {
		userRepository.deleteById(id);
		
	}

	@Override
	public User getUserById(Long id) {
		return userRepository.findById(id).orElseThrow();
	}

	@Override
	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	@Override
	public Page<User> getPaginatedUsers(Pageable pageable) {
		return userRepository.findAll(pageable);
	}

	@Override
	public Page<User> getFilteredUsers(String name, String email, String role, String sortBy, String sortDir,int page, int size) {
		Specification<User> specification =Specification
				.where(UserSpecification.hasName(name))
				.and(UserSpecification.hasEmail(email))
				.and(UserSpecification.hasRole(role));
		
		List<String> allowedFields = List.of("id","name","email","role");
		
		if(sortBy==null || !allowedFields.contains(sortBy)) {
			sortBy = "id";
		}
		
		Sort sort = "desc".equalsIgnoreCase(sortDir)
				? Sort.by(sortBy).descending()
				: Sort.by(sortBy).ascending();
		
		Pageable pageable = PageRequest.of(page, size, sort);
		return userRepository.findAll(specification,pageable);
	}

}
