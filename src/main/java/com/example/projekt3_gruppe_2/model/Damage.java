package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;

// Jesper
public class Damage {
    private int damageId;
    private String description;
    private BigDecimal price;

    public Damage() {
    }

    public Damage(int damageId, String description, BigDecimal price) {
        this.damageId = damageId;
        this.description = description;
        this.price = price;
    }

    public int getDamageId() {
        return damageId;
    }

    public void setDamageId(int damageId) {
        this.damageId = damageId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
