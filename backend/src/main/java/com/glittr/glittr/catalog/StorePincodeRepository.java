package com.glittr.glittr.catalog;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StorePincodeRepository extends JpaRepository<StorePincode, String> {

	List<StorePincode> findAllByOrderByPincode();
}
