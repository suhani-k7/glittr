package com.quickdrop.quickdrop.catalog;

import java.util.List;

public record AdminStoreResponse(Long id, String name, String address, List<String> pincodes) {
}
