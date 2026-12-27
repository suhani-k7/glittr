package com.quickdrop.quickdrop.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Says which store serves a pincode. */
@Entity
public class StorePincode {

	@Id
	private String pincode;
	private Long storeId;

	protected StorePincode() {
	} // for JPA

	public StorePincode(String pincode, Long storeId) {
		this.pincode = pincode;
		this.storeId = storeId;
	}

	public String getPincode() {
		return pincode;
	}

	public Long getStoreId() {
		return storeId;
	}
}
