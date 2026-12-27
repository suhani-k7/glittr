package com.quickdrop.quickdrop.inventory;

import java.util.List;

import com.quickdrop.quickdrop.common.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The store always comes from the token, so staff can only touch their own store. */
@RestController
@RequestMapping("/api/staff/inventory")
public class StaffInventoryController {

	private final InventoryService inventoryService;

	public StaffInventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping
	List<StoreProductResponse> list(@AuthenticationPrincipal Jwt jwt) {
		return inventoryService.listForStaff(CurrentUser.from(jwt).storeId());
	}

	@PatchMapping("/{productId}")
	StoreProductResponse changeStock(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId,
			@Valid @RequestBody ChangeStockRequest request) {
		return inventoryService.changeStock(CurrentUser.from(jwt).storeId(), productId, request.change());
	}
}
