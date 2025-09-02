package com.eic.management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.eic.management.entity.User;

public interface UserRepository extends JpaRepository<User, Long>,JpaSpecificationExecutor<User>{

	Optional<User> findByEmail(String email);
}