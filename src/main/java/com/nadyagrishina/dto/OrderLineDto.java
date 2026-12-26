package com.nadyagrishina.dto;

import java.math.BigDecimal;

public record OrderLineDto(String product, int quantity, BigDecimal price) {}
