package com.roombooking.model;

import com.roombooking.model.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {
    private int           id;
    private Booking       booking;
    private BigDecimal    amount;
    private PaymentMethod paymentMethod;
    private LocalDateTime paymentDate;
    private String        status;
    private String        referenceNumber;
    private String        notes;

    public Payment() {}

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public Booking getBooking()                 { return booking; }
    public void setBooking(Booking v)           { this.booking = v; }
    public BigDecimal getAmount()               { return amount; }
    public void setAmount(BigDecimal v)         { this.amount = v; }
    public PaymentMethod getPaymentMethod()     { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod v){ this.paymentMethod = v; }
    public LocalDateTime getPaymentDate()       { return paymentDate; }
    public void setPaymentDate(LocalDateTime v) { this.paymentDate = v; }
    public String getStatus()                   { return status; }
    public void setStatus(String v)             { this.status = v; }
    public String getReferenceNumber()          { return referenceNumber; }
    public void setReferenceNumber(String v)    { this.referenceNumber = v; }
    public String getNotes()                    { return notes; }
    public void setNotes(String v)              { this.notes = v; }
}