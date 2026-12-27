package com.quickdrop.quickdrop.catalog;

import java.util.List;

import com.quickdrop.quickdrop.common.ApiException;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreService {

	private final StoreRepository stores;
	private final StorePincodeRepository pincodes;

	public StoreService(StoreRepository stores, StorePincodeRepository pincodes) {
		this.stores = stores;
		this.pincodes = pincodes;
	}

	public StoreResponse findByPincode(String pincode) {
		return pincodes.findById(pincode)
				.map(found -> StoreResponse.from(requireStore(found.getStoreId())))
				.orElseThrow(() -> ApiException.notFound("Sorry, we don't deliver to " + pincode + " yet"));
	}

	public Store requireStore(Long storeId) {
		return stores.findById(storeId).orElseThrow(() -> ApiException.notFound("Store not found"));
	}

	public boolean serves(Long storeId, String pincode) {
		return pincodes.findById(pincode).filter(found -> found.getStoreId().equals(storeId)).isPresent();
	}

	public List<AdminStoreResponse> listStores() {
		List<StorePincode> allPincodes = pincodes.findAllByOrderByPincode();
		return stores.findAll(Sort.by("id")).stream().map(store -> withPincodes(store, allPincodes)).toList();
	}

	public AdminStoreResponse createStore(CreateStoreRequest request) {
		String name = request.name().trim();
		if (stores.existsByName(name)) {
			throw ApiException.conflict("A store with this name already exists");
		}
		return withPincodes(stores.save(new Store(name, request.address().trim())), List.of());
	}

	/** A pincode has one store, so assigning it here takes it away from its previous store. */
	@Transactional
	public AdminStoreResponse assignPincode(Long storeId, String pincode) {
		Store store = requireStore(storeId);
		pincodes.save(new StorePincode(pincode, storeId));
		return withPincodes(store, pincodes.findAllByOrderByPincode());
	}

	@Transactional
	public void removePincode(Long storeId, String pincode) {
		if (!serves(storeId, pincode)) {
			throw ApiException.notFound("This store does not serve " + pincode);
		}
		pincodes.deleteById(pincode);
	}

	private AdminStoreResponse withPincodes(Store store, List<StorePincode> allPincodes) {
		List<String> served = allPincodes.stream()
				.filter(pincode -> pincode.getStoreId().equals(store.getId()))
				.map(StorePincode::getPincode)
				.toList();
		return new AdminStoreResponse(store.getId(), store.getName(), store.getAddress(), served);
	}
}
