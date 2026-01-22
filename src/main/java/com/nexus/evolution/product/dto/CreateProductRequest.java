package com.nexus.evolution.product.dto;

public record CreateProductRequest(
	String name,
    String description,
    Long courseId
) {}
