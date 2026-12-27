package com.quickdrop.quickdrop.inventory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.quickdrop.quickdrop.catalog.ProductResponse;
import com.quickdrop.quickdrop.catalog.ProductService;
import com.quickdrop.quickdrop.catalog.StoreService;
import com.quickdrop.quickdrop.common.ApiException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

	private final InventoryRepository inventory;
	private final ProductService products;
	private final StoreService stores;

	public InventoryService(InventoryRepository inventory, ProductService products, StoreService stores) {
		this.inventory = inventory;
		this.products = products;
		this.stores = stores;
	}

	/** What customers see: active products only. */
	public List<StoreProductResponse> listForCustomers(Long storeId) {
		stores.requireStore(storeId);
		return withStock(storeId, products.listActive());
	}

	/** What store staff see: every product, including hidden ones. */
	public List<StoreProductResponse> listForStaff(Long storeId) {
		return withStock(storeId, products.listAll());
	}

	@Transactional
	public StoreProductResponse changeStock(Long storeId, Long productId, int change) {
		ProductResponse product = products.get(productId);
		inventory.createEmptyRowIfMissing(storeId, productId);
		if (inventory.changeQuantity(storeId, productId, change) == 0) {
			throw ApiException.conflict("Stock can't go below zero");
		}
		int stock = inventory.findByStoreIdAndProductId(storeId, productId).orElseThrow().getQuantity();
		return withStock(product, stock);
	}

	/**
	 * Returns false if there isn't enough stock.
	 * MANDATORY: the caller must already be in a transaction, so the stock change and
	 * the order are saved together or not at all.
	 */
	@Transactional(propagation = Propagation.MANDATORY)
	public boolean deduct(Long storeId, Long productId, int quantity) {
		return inventory.changeQuantity(storeId, productId, -quantity) == 1;
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void restore(Long storeId, Long productId, int quantity) {
		inventory.changeQuantity(storeId, productId, quantity);
	}

	private List<StoreProductResponse> withStock(Long storeId, List<ProductResponse> productList) {
		Map<Long, Integer> stockByProduct = inventory.findByStoreId(storeId).stream()
				.collect(Collectors.toMap(Inventory::getProductId, Inventory::getQuantity));
		return productList.stream()
				.map(product -> withStock(product, stockByProduct.getOrDefault(product.id(), 0)))
				.toList();
	}

	private StoreProductResponse withStock(ProductResponse product, int stock) {
		return new StoreProductResponse(product.id(), product.name(), product.description(), product.category(),
				product.pricePaise(), product.active(), stock);
	}
}
