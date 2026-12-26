package com.nadyagrishina.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MovementDto(
        long id,
        OffsetDateTime occurredAt,
        String kind,
        String product,
        String sku,
        long warehouseId,
        String warehouse,
        int delta,
        String reason,
        UUID transferId,
        Long orderId
) {}
