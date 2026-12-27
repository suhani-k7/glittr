package com.quickdrop.quickdrop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.quickdrop.quickdrop.auth.User;
import com.quickdrop.quickdrop.auth.UserRepository;
import com.quickdrop.quickdrop.catalog.ProductRepository;
import com.quickdrop.quickdrop.catalog.Store;
import com.quickdrop.quickdrop.catalog.StorePincodeRepository;
import com.quickdrop.quickdrop.catalog.StoreRepository;
import com.quickdrop.quickdrop.common.Role;
import com.quickdrop.quickdrop.inventory.Inventory;
import com.quickdrop.quickdrop.inventory.InventoryRepository;
import com.quickdrop.quickdrop.order.Order;
import com.quickdrop.quickdrop.order.OrderRepository;
import com.quickdrop.quickdrop.support.IntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

/** Checks the seed data and that the database itself rejects bad rows. */
class DatabaseSchemaTests extends IntegrationTest {

	@Autowired
	UserRepository users;
	@Autowired
	StoreRepository stores;
	@Autowired
	StorePincodeRepository pincodes;
	@Autowired
	ProductRepository products;
	@Autowired
	InventoryRepository inventory;
	@Autowired
	OrderRepository orders;

	@Test
	void seedsStoresPincodesAndProducts() {
		assertThat(stores.existsByName("QuickDrop Sector 14")).isTrue();
		assertThat(stores.existsByName("QuickDrop Cyber City")).isTrue();
		assertThat(pincodes.findById("122001")).isPresent();
		assertThat(pincodes.findById("122002")).isPresent();
		assertThat(products.count()).isGreaterThanOrEqualTo(15);
	}

	@Test
	void demoUsersAreNotLoadedOutsideTheDevProfile() {
		assertThat(users.existsByEmail("admin@quickdrop.test")).isFalse();
	}

	@Test
	void rejectsNegativeStock() {
		Store store = stores.save(new Store("Schema test store", "Somewhere"));
		Long productId = products.findAll().getFirst().getId();

		assertThatThrownBy(() -> inventory.saveAndFlush(new Inventory(store.getId(), productId, -1)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void rejectsStaffWithoutAStore() {
		assertThatThrownBy(() -> users.saveAndFlush(
				new User("nostore@example.com", "hash", "No Store", Role.STORE_STAFF, null)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void idempotencyKeyIsUniquePerCustomer() {
		Long storeId = stores.findAll().getFirst().getId();
		Long first = users.save(new User("schema1@example.com", "hash", "One", Role.CUSTOMER, null)).getId();
		Long second = users.save(new User("schema2@example.com", "hash", "Two", Role.CUSTOMER, null)).getId();

		orders.saveAndFlush(order(first, storeId));
		orders.saveAndFlush(order(second, storeId)); // same key, different customer: allowed

		assertThatThrownBy(() -> orders.saveAndFlush(order(first, storeId)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	private Order order(Long customerId, Long storeId) {
		Order order = new Order(customerId, storeId, "122001", "Test address", "same-key");
		order.addItem(products.findAll().getFirst().getId(), "Test product", 1000, 1);
		return order;
	}
}
