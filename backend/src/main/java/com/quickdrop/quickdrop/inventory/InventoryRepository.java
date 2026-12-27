package com.quickdrop.quickdrop.inventory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	List<Inventory> findByStoreId(Long storeId);

	Optional<Inventory> findByStoreIdAndProductId(Long storeId, Long productId);
}
