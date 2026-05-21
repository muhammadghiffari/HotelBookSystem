package com.roombooking.model;

import java.time.LocalDateTime;

public class Customer {
    private int           id;
    private String        name;
    private String        phone;
    private String        email;
    private String        idCardNumber;
    private String        address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Customer() {}

    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }
    public String getName()                  { return name; }
    public void setName(String v)            { this.name = v; }
    public String getPhone()                 { return phone; }
    public void setPhone(String v)           { this.phone = v; }
    public String getEmail()                 { return email; }
    public void setEmail(String v)           { this.email = v; }
    public String getIdCardNumber()          { return idCardNumber; }
    public void setIdCardNumber(String v)    { this.idCardNumber = v; }
    public String getAddress()               { return address; }
    public void setAddress(String v)         { this.address = v; }
    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime v){ this.createdAt = v; }
    public LocalDateTime getUpdatedAt()      { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v){ this.updatedAt = v; }

    @Override public String toString() { return name + " (" + phone + ")"; }
}