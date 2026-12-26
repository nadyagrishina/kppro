package com.nadyagrishina.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

// ORDER je klíčové slovo v JPQL.
@Entity(name = "SalesOrder")
@Table(name = "orders")
public class Order extends WithGeneratedId {
    @ManyToOne(optional = false)
    private Customer customer;
    private OffsetDateTime createdAt = OffsetDateTime.now();
    private OffsetDateTime shippedAt;
    private String status = "ACCEPTED";

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getShippedAt() {
        return shippedAt;
    }

    public void setShippedAt(OffsetDateTime shippedAt) {
        this.shippedAt = shippedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
