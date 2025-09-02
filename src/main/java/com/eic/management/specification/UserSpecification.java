package com.eic.management.specification;

import org.springframework.data.jpa.domain.Specification;

import com.eic.management.entity.User;

public class UserSpecification {

	public static Specification<User> hasName(String name){
		return (root,query,cb)->
				(name==null || name.isEmpty())
				? null
			    : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase()+ "%");
	}
	
	public static Specification<User> hasEmail(String email){
		return (root,query,cb)->
		       (email==null || email.isEmpty())
		       ? null
		       : cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase()+ "%");
	}
	
	public static Specification<User> hasRole(String role){
		return (root,query, cb)->
		       (role==null ||role.isEmpty())
		       ? null
		       : cb.equal(cb.lower(root.get("role")), "%" + role);
	}
}
