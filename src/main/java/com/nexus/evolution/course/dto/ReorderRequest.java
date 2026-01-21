package com.nexus.evolution.course.dto;

import java.util.List;

public record ReorderRequest(
    List<Long> orderedIds
) {}