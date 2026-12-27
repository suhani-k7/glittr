package com.quickdrop.quickdrop.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private String description;
	private String category;
	private long pricePaise;
	private boolean active;

	protected Product() {
	} // for JPA

	public Product(String name, String description, String category, long pricePaise, boolean active) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.pricePaise = pricePaise;
		this.active = active;
	}

	public void update(String name, String description, String category, long pricePaise, boolean active) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.pricePaise = pricePaise;
		this.active = active;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getCategory() {
		return category;
	}

	public long getPricePaise() {
		return pricePaise;
	}

	public boolean isActive() {
		return active;
	}
}
