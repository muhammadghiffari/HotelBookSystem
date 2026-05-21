package com.roombooking.dao;

import com.roombooking.model.Booking;
import com.roombooking.model.Payment;
import com.roombooking.model.enums.PaymentMethod;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PaymentDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentDAO.class);

    public Payment save(Payment payment) {
        String sql = "INSERT INTO payments (booking_id, amount, payment_method, status, " +
                     "reference_number, notes) VALUES (?,?,?,?,?,?) RETURNING id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, payment.getBooking().getId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod().name());
            ps.setString(4, payment.getStatus());
            ps.setString(5, payment.getReferenceNumber());
            ps.setString(6, payment.getNotes());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    payment.setId(rs.getInt(1));
                    LOGGER.info("Payment saved successfully with ID: {} for Booking ID: {}", payment.getId(), payment.getBooking().getId());
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error saving payment for Booking ID: {}", payment.getBooking().getId(), e);
            throw new RuntimeException("Error saving payment", e);
        }
        return payment;
    }

    public List<Payment> findByBookingId(int bookingId) {
        String sql = "SELECT p.id, p.amount, p.payment_method, p.payment_date, p.status, " +
                     "p.reference_number, p.notes FROM payments p WHERE p.booking_id=? ORDER BY p.payment_date";
        List<Payment> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("id"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
                    p.setStatus(rs.getString("status"));
                    p.setReferenceNumber(rs.getString("reference_number"));
                    p.setNotes(rs.getString("notes"));
                    Timestamp pd = rs.getTimestamp("payment_date");
                    if (pd != null) p.setPaymentDate(pd.toLocalDateTime());
                    Booking bk = new Booking(); bk.setId(bookingId);
                    p.setBooking(bk);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error loading payments for Booking ID: {}", bookingId, e);
            throw new RuntimeException("Error loading payments", e);
        }
        return list;
    }

    public List<Payment> findAll(String keyword) {
        String sql = "SELECT p.*, b.booking_code, c.name as customer_name " +
                     "FROM payments p " +
                     "JOIN bookings b ON p.booking_id = b.id " +
                     "JOIN customers c ON b.customer_id = c.id ";
        
        boolean hasSearch = keyword != null && !keyword.trim().isEmpty();
        if (hasSearch) {
            sql += "WHERE b.booking_code ILIKE ? OR c.name ILIKE ? OR p.reference_number ILIKE ? ";
        }
        sql += "ORDER BY p.payment_date DESC";

        List<Payment> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            
            if (hasSearch) {
                String likeKw = "%" + keyword.trim() + "%";
                ps.setString(1, likeKw);
                ps.setString(2, likeKw);
                ps.setString(3, likeKw);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setId(rs.getInt("id"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
                    p.setStatus(rs.getString("status"));
                    p.setReferenceNumber(rs.getString("reference_number"));
                    p.setNotes(rs.getString("notes"));
                    Timestamp pd = rs.getTimestamp("payment_date");
                    if (pd != null) p.setPaymentDate(pd.toLocalDateTime());

                    Booking bk = new Booking();
                    bk.setId(rs.getInt("booking_id"));
                    bk.setBookingCode(rs.getString("booking_code"));
                    
                    com.roombooking.model.Customer cust = new com.roombooking.model.Customer();
                    cust.setName(rs.getString("customer_name"));
                    bk.setCustomer(cust);
                    
                    p.setBooking(bk);
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error loading payments", e);
            throw new RuntimeException("Error loading payments", e);
        }
        return list;
    }

    public java.math.BigDecimal getTotalRevenue() {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COALESCE(SUM(amount),0) FROM payments WHERE status='COMPLETED'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            LOGGER.error("Error calculating total revenue", e);
            throw new RuntimeException("Error getting revenue", e);
        }
        return java.math.BigDecimal.ZERO;
    }
}
