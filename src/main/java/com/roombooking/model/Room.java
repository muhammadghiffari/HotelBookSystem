package com.roombooking.model;

import com.roombooking.model.enums.RoomStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Room {
    private int           id;
    private String        roomNumber;
    private RoomType      roomType;
    private int           floor;
    private int           capacity;
    private BigDecimal    pricePerNight;
    private RoomStatus    status;
    private String        description;
    private List<String>  amenities = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Room() {}

    // Getters & Setters
    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }
    public String getRoomNumber()            { return roomNumber; }
    public void setRoomNumber(String v)      { this.roomNumber = v; }
    public RoomType getRoomType()            { return roomType; }
    public void setRoomType(RoomType v)      { this.roomType = v; }
    public int getFloor()                    { return floor; }
    public void setFloor(int v)              { this.floor = v; }
    public int getCapacity()                 { return capacity; }
    public void setCapacity(int v)           { this.capacity = v; }
    public BigDecimal getPricePerNight()     { return pricePerNight; }
    public void setPricePerNight(BigDecimal v){ this.pricePerNight = v; }
    public RoomStatus getStatus()            { return status; }
    public void setStatus(RoomStatus v)      { this.status = v; }
    public String getDescription()           { return description; }
    public void setDescription(String v)     { this.description = v; }
    public List<String> getAmenities()       { return amenities; }
    public void setAmenities(List<String> v) { this.amenities = v; }
    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime v){ this.createdAt = v; }
    public LocalDateTime getUpdatedAt()      { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v){ this.updatedAt = v; }

    @Override public String toString() {
        return String.format("Room %s (%s) — Floor %d", roomNumber,
            roomType != null ? roomType.getTypeName() : "", floor);
    }
}