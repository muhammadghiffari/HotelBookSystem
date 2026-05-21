package com.roombooking.model;

import com.roombooking.model.enums.StaffRole;
import java.time.LocalDateTime;

public class Staff {
    private int           id;
    private String        name;
    private String        username;
    private String        passwordHash;
    private StaffRole     role;
    private boolean       isActive;
    private LocalDateTime createdAt;

    public Staff() {}

    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }
    public String getName()                  { return name; }
    public void setName(String v)            { this.name = v; }
    public String getUsername()              { return username; }
    public void setUsername(String v)        { this.username = v; }
    public String getPasswordHash()          { return passwordHash; }
    public void setPasswordHash(String v)    { this.passwordHash = v; }
    public StaffRole getRole()               { return role; }
    public void setRole(StaffRole v)         { this.role = v; }
    public boolean isActive()                { return isActive; }
    public void setActive(boolean v)         { this.isActive = v; }
    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime v){ this.createdAt = v; }

    @Override public String toString() { return name + " [" + role + "]"; }
}