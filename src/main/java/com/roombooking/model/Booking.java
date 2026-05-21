package com.roombooking.model;

import com.roombooking.model.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Booking {
    private int           id;
    private String        bookingCode;
    private Room          room;
    private Customer      customer;
    private LocalDate     checkinDate;
    private LocalDate     checkoutDate;
    private BookingStatus status;
    private BigDecimal    totalPrice;
    private String        notes;
    private Staff         createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Booking() {}

    public long getNights() {
        if (checkinDate == null || checkoutDate == null) return 0;
        return ChronoUnit.DAYS.between(checkinDate, checkoutDate);
    }

    // Getters & Setters
    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }
    public String getBookingCode()            { return bookingCode; }
    public void setBookingCode(String v)      { this.bookingCode = v; }
    public Room getRoom()                     { return room; }
    public void setRoom(Room v)               { this.room = v; }
    public Customer getCustomer()             { return customer; }
    public void setCustomer(Customer v)       { this.customer = v; }
    public LocalDate getCheckinDate()         { return checkinDate; }
    public void setCheckinDate(LocalDate v)   { this.checkinDate = v; }
    public LocalDate getCheckoutDate()        { return checkoutDate; }
    public void setCheckoutDate(LocalDate v)  { this.checkoutDate = v; }
    public BookingStatus getStatus()          { return status; }
    public void setStatus(BookingStatus v)    { this.status = v; }
    public BigDecimal getTotalPrice()         { return totalPrice; }
    public void setTotalPrice(BigDecimal v)   { this.totalPrice = v; }
    public String getNotes()                  { return notes; }
    public void setNotes(String v)            { this.notes = v; }
    public Staff getCreatedBy()               { return createdBy; }
    public void setCreatedBy(Staff v)         { this.createdBy = v; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public LocalDateTime getUpdatedAt()       { return updatedAt; }
    public void setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }
}