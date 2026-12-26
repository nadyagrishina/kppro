package com.nadyagrishina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_revenue")
public class Revenue {
    @Embeddable
    public record Key(Long orderId, Long productId, Long categoryId) {}

    @EmbeddedId
    private Key id;
    private BigDecimal amount;

    public Key getId() {
        return id;
    }

    public void setId(Key id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
