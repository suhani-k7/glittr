package com.quickdrop.quickdrop.auth;

import com.quickdrop.quickdrop.common.Role;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String email;
	private String passwordHash;
	private String fullName;
	@Enumerated(EnumType.STRING)
	private Role role;
	private Long storeId; // only set for STORE_STAFF

	protected User() {
	} // for JPA

	public User(String email, String passwordHash, String fullName, Role role, Long storeId) {
		this.email = email;
		this.passwordHash = passwordHash;
		this.fullName = fullName;
		this.role = role;
		this.storeId = storeId;
	}

	public Long getId() {
		return id;
	}

	public String getEmail() {
		return email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getFullName() {
		return fullName;
	}

	public Role getRole() {
		return role;
	}

	public Long getStoreId() {
		return storeId;
	}
}
