package com.quickdrop.quickdrop.inventory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	List<Inventory> findByStoreId(Long storeId);

	Optional<Inventory> findByStoreIdAndProductId(Long storeId, Long productId);

	/**
	 * Checks and changes stock in one SQL statement. Postgres locks the row while it runs,
	 * so two requests can never both take the last unit.
	 * change is negative to take stock out. Returns 1 if it worked, 0 if there wasn't enough.
	 */
	@Modifying
	@Query("""
			update Inventory i set i.quantity = i.quantity + :change
			where i.storeId = :storeId and i.productId = :productId and i.quantity + :change >= 0""")
	int changeQuantity(Long storeId, Long productId, int change);

	@Modifying
	@Query(nativeQuery = true, value = """
			insert into inventory (store_id, product_id, quantity) values (:storeId, :productId, 0)
			on conflict (store_id, product_id) do nothing""")
	void createEmptyRowIfMissing(Long storeId, Long productId);
}
