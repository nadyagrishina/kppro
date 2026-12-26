package com.nadyagrishina.dto;

public record MovementRequest(Kind kind, long productId, long warehouseId,
                              Long destinationId, Integer quantity, String reason) {
    public enum Kind { RECEIPT, TRANSFER, ADJUSTMENT }
}
