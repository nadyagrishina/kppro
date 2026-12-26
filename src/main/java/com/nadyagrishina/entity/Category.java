package com.nadyagrishina.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category extends WithGeneratedId {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
