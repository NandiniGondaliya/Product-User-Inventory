package com.eic.management.specification;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

import com.eic.management.entity.Product;

public class ProductSpecification {

    public static Specification<Product> hasName(String name){
        return (root, query, cb) ->
                (name == null || name.isEmpty())
                        ? null
                        : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Product> hasMinPrice(BigDecimal minPrice){
        return (root, query, cb) ->
                (minPrice == null)
                        ? null
                        : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Product> hasMaxPrice(BigDecimal maxPrice){
        return (root, query, cb) ->
                (maxPrice == null)
                        ? null
                        : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    public static Specification<Product> hasCreatedBy(Long createdBy){
        return (root, query, cb) ->
                (createdBy == null)
                        ? null
                        : cb.equal(root.get("createdBy").get("id"), createdBy);
    }
}
