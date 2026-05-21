package com.roombooking.service;

import com.roombooking.config.AppConstants;
import com.roombooking.dao.*;
import com.roombooking.exception.*;
import com.roombooking.model.*;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.model.enums.PaymentMethod;
import com.roombooking.model.enums.RoomStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookingService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingService.class);
    private final BookingDAO bookingDAO;
    private final CustomerService customerService;
    private final PaymentDAO paymentDAO;
    private final RoomDAO roomDAO;

    public BookingService(BookingDAO bookingDAO, CustomerService customerService, PaymentDAO paymentDAO, RoomDAO roomDAO) {
        this.bookingDAO = bookingDAO;
        this.customerService = customerService;
        this.paymentDAO = paymentDAO;
        this.roomDAO = roomDAO;
    }

    public BookingService() {
        this(new BookingDAO(), new CustomerService(), new PaymentDAO(), new RoomDAO());
    }

    public List<Booking> getAllBookings()                        { return bookingDAO.findAll(); }
    public List<Booking> getByStatus(BookingStatus s)           { return bookingDAO.findByStatus(s); }
    public List<Booking> searchByCustomer(String name)          { return bookingDAO.searchByCustomerName(name); }
    public List<Customer> getAllCustomers()                      { return customerService.getAllCustomers(); }
    public List<Customer> searchCustomers(String kw)            { return customerService.searchCustomers(kw); }
    public Customer       saveCustomer(Customer c)              { return customerService.saveCustomer(c); }
    public void           updateCustomer(Customer c)            { customerService.updateCustomer(c); }
    public void           deleteCustomer(int id)                { customerService.deleteCustomer(id); }
    public int            countByStatus(BookingStatus s)        { return bookingDAO.countByStatus(s); }
    public BigDecimal     getTotalRevenue()                     { return paymentDAO.getTotalRevenue(); }

    public Booking createBooking(Room room, Customer customer,
                                 LocalDate checkin, LocalDate checkout,
                                 String notes, Staff createdBy) {
        if (room == null) throw new IllegalArgumentException("Room cannot be null");
        if (customer == null) throw new IllegalArgumentException("Customer cannot be null");
        if (createdBy == null) throw new IllegalArgumentException("Staff cannot be null");

        LOGGER.info("Attempting to create booking for customer: {} in room: {}", customer.getName(), room.getRoomNumber());
        
        if (!checkin.isBefore(checkout))
            throw new InvalidDateRangeException("Checkout date must be after checkin date");
        if (checkin.isBefore(LocalDate.now()))
            throw new InvalidDateRangeException("Checkin date cannot be in the past");

        long nights = ChronoUnit.DAYS.between(checkin, checkout);
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking();
        booking.setBookingCode(generateBookingCode());
        booking.setRoom(room);
        booking.setCustomer(customer);
        booking.setCheckinDate(checkin);
        booking.setCheckoutDate(checkout);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTotalPrice(total);
        booking.setNotes(notes);
        booking.setCreatedBy(createdBy);

        bookingDAO.save(booking);
        roomDAO.updateStatus(room.getId(), RoomStatus.RESERVED);
        
        LOGGER.info("Booking created successfully. Code: {}", booking.getBookingCode());
        return booking;
    }

    public void checkIn(int bookingId) {
        LOGGER.info("Processing check-in for booking ID: {}", bookingId);
        Booking booking = bookingDAO.findById(bookingId)
                                    .orElseThrow(() -> new BookingNotFoundException("Booking with ID " + bookingId + " not found."));

        if (booking.getStatus() == BookingStatus.CHECKED_IN) {
            throw new InvalidBookingStateException("Booking is already checked in.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingStateException("Cannot check in a cancelled booking.");
        }

        bookingDAO.updateStatus(bookingId, BookingStatus.CHECKED_IN);
        roomDAO.updateStatus(booking.getRoom().getId(), RoomStatus.OCCUPIED);
        LOGGER.info("Check-in completed for booking ID: {}", bookingId);
    }

    public void checkOut(int bookingId, PaymentMethod method, String refNum, Staff processedBy) {
        LOGGER.info("Processing check-out for booking ID: {}", bookingId);
        Booking booking = bookingDAO.findById(bookingId)
                                    .orElseThrow(() -> new BookingNotFoundException("Booking with ID " + bookingId + " not found."));

        if (method == null) throw new IllegalArgumentException("Payment method cannot be null");
        if (processedBy == null) throw new IllegalArgumentException("Processed by staff cannot be null");

        if (booking.getStatus() == BookingStatus.CHECKED_OUT) {
            throw new InvalidBookingStateException("Booking is already checked out.");
        }
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new InvalidBookingStateException("Booking is not checked in.");
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalPrice());
        payment.setPaymentMethod(method);
        payment.setStatus("COMPLETED");
        payment.setReferenceNumber(refNum);
        paymentDAO.save(payment);

        bookingDAO.updateStatus(bookingId, BookingStatus.CHECKED_OUT);
        roomDAO.updateStatus(booking.getRoom().getId(), RoomStatus.AVAILABLE);
        LOGGER.info("Check-out completed for booking ID: {}. Payment processed.", bookingId);
    }

    public void cancelBooking(int bookingId) {
        LOGGER.info("Processing cancellation for booking ID: {}", bookingId);
        Booking booking = bookingDAO.findById(bookingId)
                                    .orElseThrow(() -> new BookingNotFoundException("Booking with ID " + bookingId + " not found."));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingStateException("Booking is already cancelled.");
        }
        if (booking.getStatus() == BookingStatus.CHECKED_OUT) {
            throw new InvalidBookingStateException("Cannot cancel a checked out booking.");
        }

        bookingDAO.updateStatus(bookingId, BookingStatus.CANCELLED);
        roomDAO.updateStatus(booking.getRoom().getId(), RoomStatus.AVAILABLE);
        LOGGER.info("Booking ID: {} cancelled successfully.", bookingId);
    }

    public List<Payment> getPaymentsByBooking(int bookingId) {
        return paymentDAO.findByBookingId(bookingId);
    }

    public List<Payment> getAllPayments() {
        return paymentDAO.findAll(null);
    }

    public List<Payment> searchPayments(String keyword) {
        return paymentDAO.findAll(keyword);
    }

    public void updateBooking(Booking booking) { 
        LOGGER.info("Updating booking ID: {}", booking.getId());
        bookingDAO.update(booking); 
    }
    
    public void deleteBooking(int id) { 
        LOGGER.info("Deleting booking ID: {}", id);
        bookingDAO.delete(id); 
    }

    private String generateBookingCode() {
        return AppConstants.BOOKING_PREFIX + "-" +
               UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
