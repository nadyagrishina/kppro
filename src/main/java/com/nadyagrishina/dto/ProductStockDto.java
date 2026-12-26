package com.nadyagrishina.dto;

import java.util.Map;

public record ProductStockDto(
        String sku,
        String name,
        Map<String, Long> warehouses,
        long total,
        long toOrder
) {}
