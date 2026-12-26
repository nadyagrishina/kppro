package com.nadyagrishina.dto;

import java.util.List;

public record OrderRequest(long customerId, List<OrderItemDto> items) {}
