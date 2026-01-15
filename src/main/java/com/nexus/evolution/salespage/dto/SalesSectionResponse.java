package com.nexus.evolution.salespage.dto;

import com.nexus.evolution.salespage.aggregate.SalesSectionType;

public record SalesSectionResponse(
	    SalesSectionType type,
	    Integer position,
	    String content
	) {}

