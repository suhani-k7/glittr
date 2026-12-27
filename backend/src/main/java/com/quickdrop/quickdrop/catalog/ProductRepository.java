package com.quickdrop.quickdrop.catalog;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

	boolean existsByName(String name);

	List<Product> findAllByOrderByCategoryAscNameAsc();

	List<Product> findByActiveTrueOrderByCategoryAscNameAsc();
}
