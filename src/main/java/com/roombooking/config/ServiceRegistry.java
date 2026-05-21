package com.roombooking.config;

import com.roombooking.dao.*;
import com.roombooking.service.*;

/**
 * ServiceRegistry implements a simple Dependency Injection (DI) container.
 * In a professional Java application (without Spring), using a registry or
 * factory for Singletons is a best practice to avoid instantiating DAOs and 
 * Services repeatedly across different UI panels.
 */
public final class ServiceRegistry {

    // DAOs
    private static final AuditDAO auditDAO = new AuditDAO();
    private static final BookingDAO bookingDAO = new BookingDAO();
    private static final CustomerDAO customerDAO = new CustomerDAO();
    private static final PaymentDAO paymentDAO = new PaymentDAO();
    private static final RoomDAO roomDAO = new RoomDAO();
    private static final RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
    private static final StaffDAO staffDAO = new StaffDAO();

    // Services
    private static final AuditService auditService = new AuditService(auditDAO);
    private static final CustomerService customerService = new CustomerService(customerDAO);
    private static final RoomService roomService = new RoomService(roomDAO, roomTypeDAO);
    private static final BookingService bookingService = new BookingService(bookingDAO, customerService, paymentDAO, roomDAO);
    private static final StaffService staffService = new StaffService(staffDAO);

    private ServiceRegistry() {} // Prevent instantiation

    public static AuditService getAuditService()       { return auditService; }
    public static BookingService getBookingService()   { return bookingService; }
    public static CustomerService getCustomerService() { return customerService; }
    public static RoomService getRoomService()         { return roomService; }
    public static StaffService getStaffService()       { return staffService; }
}
