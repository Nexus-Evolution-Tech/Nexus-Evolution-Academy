package com.nexus.evolution.salespage.dto;

public record CreateSalesPageRequest(
		String slug,
		String title,
		String metaTitle,
		String metaDescription,
		Integer version,
	    Long productId
	) {}

