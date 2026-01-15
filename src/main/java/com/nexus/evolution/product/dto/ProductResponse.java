package com.nexus.evolution.product.dto;

import com.nexus.evolution.product.ProductType;

public record ProductResponse(
	    Long id,
	    String name,
	    String description,
	    ProductType type,
	    Boolean active,
	    Long courseId
	) {}
