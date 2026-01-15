package com.nexus.evolution.salespage.dto;

import java.util.List;

public record SalesPageResponse(
	    Long id,
	    String slug,
	    Boolean active,
	    List<SalesSectionResponse> sections
	) {}
