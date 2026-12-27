package com.quickdrop.quickdrop.catalog;

import com.quickdrop.quickdrop.common.ApiException;

import org.springframework.stereotype.Service;

@Service
public class StoreService {

	private final StoreRepository stores;

	public StoreService(StoreRepository stores) {
		this.stores = stores;
	}

	public Store requireStore(Long storeId) {
		return stores.findById(storeId).orElseThrow(() -> ApiException.notFound("Store not found"));
	}
}
