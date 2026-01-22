package com.nexus.evolution.salespage.dto;

import java.util.List;

public record ReorderSalesSectionsRequest(
		List<Long> orderedSectionIds
	) {}
