package com.quickdrop.quickdrop.catalog;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stores")
public class AdminStoreController {

	private final StoreService storeService;

	public AdminStoreController(StoreService storeService) {
		this.storeService = storeService;
	}

	@GetMapping
	List<AdminStoreResponse> list() {
		return storeService.listStores();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	AdminStoreResponse create(@Valid @RequestBody CreateStoreRequest request) {
		return storeService.createStore(request);
	}

	@PutMapping("/{storeId}/pincodes/{pincode}")
	AdminStoreResponse assignPincode(@PathVariable Long storeId, @PathVariable @ValidPincode String pincode) {
		return storeService.assignPincode(storeId, pincode);
	}

	@DeleteMapping("/{storeId}/pincodes/{pincode}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void removePincode(@PathVariable Long storeId, @PathVariable @ValidPincode String pincode) {
		storeService.removePincode(storeId, pincode);
	}
}
