package com.roombooking.model;

import java.math.BigDecimal;

public class RoomType {
    private int id;
    private String typeName;
    private String description;
    private BigDecimal basePrice;

    public RoomType() {}
    public RoomType(int id, String typeName, String description, BigDecimal basePrice) {
        this.id = id; this.typeName = typeName;
        this.description = description; this.basePrice = basePrice;
    }

    // Getters & Setters
    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }
    public String getTypeName()            { return typeName; }
    public void setTypeName(String v)      { this.typeName = v; }
    public String getDescription()         { return description; }
    public void setDescription(String v)   { this.description = v; }
    public BigDecimal getBasePrice()       { return basePrice; }
    public void setBasePrice(BigDecimal v) { this.basePrice = v; }

    @Override public String toString() { return typeName; }
}