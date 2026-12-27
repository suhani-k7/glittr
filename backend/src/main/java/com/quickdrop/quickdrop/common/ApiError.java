package com.quickdrop.quickdrop.common;

import java.util.Map;

/** The JSON body of every error. "fields" maps an invalid field to its problem, and is empty otherwise. */
public record ApiError(int status, String message, Map<String, String> fields) {

	public ApiError(int status, String message) {
		this(status, message, Map.of());
	}
}
