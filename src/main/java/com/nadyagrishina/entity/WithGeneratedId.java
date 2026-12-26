package com.nadyagrishina.entity;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class WithGeneratedId {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }
}
