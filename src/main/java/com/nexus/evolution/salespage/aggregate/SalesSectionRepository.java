package com.nexus.evolution.salespage.aggregate;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesSectionRepository extends JpaRepository<SalesSection, Long> {
    List<SalesSection> findBySalesPageIdOrderByPosition(Long salesPageId);
}
