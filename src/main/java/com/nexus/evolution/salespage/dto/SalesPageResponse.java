package com.nexus.evolution.salespage.dto;

import java.util.List;

public record SalesPageResponse(
	    Long id,
	    String slug,
	    String title,
		String metaTitle,
		String metaDescription,
		Integer version,
		Long productId,
	    Boolean active,
	    List<SalesSectionResponse> sections
	) {}
