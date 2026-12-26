package com.nadyagrishina.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderDto(
        long id,
        String customer,
        OffsetDateTime createdAt,
        String status,
        BigDecimal total,
        List<OrderLineDto> lines
) {}
