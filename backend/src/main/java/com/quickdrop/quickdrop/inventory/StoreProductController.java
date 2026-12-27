package com.quickdrop.quickdrop.inventory;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lives in inventory, not catalog, because it needs stock. That way inventory depends on
 * catalog but never the other way round.
 */
@RestController
public class StoreProductController {

	private final InventoryService inventoryService;

	public StoreProductController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping("/api/stores/{storeId}/products")
	List<StoreProductResponse> list(@PathVariable Long storeId) {
		return inventoryService.listForCustomers(storeId);
	}
}
