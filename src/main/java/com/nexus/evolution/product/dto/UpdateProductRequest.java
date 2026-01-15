package com.nexus.evolution.product.dto;

public record UpdateProductRequest(
	    String name,
	    String description,
	    Boolean active
	) {}