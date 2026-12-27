package com.glittr.glittr.catalog;

public record StoreResponse(Long id, String name, String address) {

	static StoreResponse from(Store store) {
		return new StoreResponse(store.getId(), store.getName(), store.getAddress());
	}
}
