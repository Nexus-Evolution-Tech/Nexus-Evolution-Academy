package com.nexus.evolution.product.dto;

import com.nexus.evolution.product.ProductType;

public record CreateProductRequest(
	String name,
    String description,
    ProductType type,
    Long courseId
) {}
