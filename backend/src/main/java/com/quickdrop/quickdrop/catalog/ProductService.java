package com.quickdrop.quickdrop.catalog;

import java.util.Collection;
import java.util.List;

import com.quickdrop.quickdrop.common.ApiException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	private final ProductRepository products;

	public ProductService(ProductRepository products) {
		this.products = products;
	}

	public List<ProductResponse> listAll() {
		return products.findAllByOrderByCategoryAscNameAsc().stream().map(ProductResponse::from).toList();
	}

	public List<ProductResponse> listActive() {
		return products.findByActiveTrueOrderByCategoryAscNameAsc().stream().map(ProductResponse::from).toList();
	}

	/** Ids that don't exist are simply missing from the result. */
	public List<ProductResponse> findByIds(Collection<Long> ids) {
		return products.findAllById(ids).stream().map(ProductResponse::from).toList();
	}

	public ProductResponse get(Long id) {
		return ProductResponse.from(requireProduct(id));
	}

	public ProductResponse create(ProductRequest request) {
		String name = request.name().trim();
		requireUnusedName(name);
		Product product = new Product(name, request.description().trim(), request.category().trim(),
				request.pricePaise(), request.isActive());
		return ProductResponse.from(products.save(product));
	}

	@Transactional
	public ProductResponse update(Long id, ProductRequest request) {
		Product product = requireProduct(id);
		String name = request.name().trim();
		if (!product.getName().equals(name)) {
			requireUnusedName(name);
		}
		// No save() needed: JPA writes changes to a loaded entity when the transaction ends.
		product.update(name, request.description().trim(), request.category().trim(), request.pricePaise(),
				request.isActive());
		return ProductResponse.from(product);
	}

	private Product requireProduct(Long id) {
		return products.findById(id).orElseThrow(() -> ApiException.notFound("Product not found"));
	}

	private void requireUnusedName(String name) {
		if (products.existsByName(name)) {
			throw ApiException.conflict("A product with this name already exists");
		}
	}
}
