package com.nadyagrishina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Embeddable
    public record Key(Long orderId, Long productId) {}

    @EmbeddedId
    private Key id;
    private int quantity;
    private BigDecimal unitPrice;

    public Key getId() {
        return id;
    }

    public void setId(Key id) {
        this.id = id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
