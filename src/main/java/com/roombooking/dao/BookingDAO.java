package com.roombooking.dao;

import com.roombooking.model.*;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.model.enums.RoomStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookingDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingDAO.class);

    private static final String SELECT_BASE =
        "SELECT b.id, b.booking_code, b.checkin_date, b.checkout_date, " +
        "       b.status, b.total_price, b.notes, b.created_at, " +
        "       r.id AS r_id, r.room_number, r.floor, r.price_per_night AS r_price, " +
        "       r.status AS r_status, r.description AS r_desc, " +
        "       rt.id AS rt_id, rt.type_name, rt.base_price, " +
        "       c.id AS c_id, c.name AS c_name, c.phone, c.email " +
        "FROM bookings b " +
        "JOIN rooms r ON b.room_id = r.id " +
        "JOIN room_types rt ON r.room_type_id = rt.id " +
        "JOIN customers c ON b.customer_id = c.id ";

    public List<Booking> findAll() {
        List<Booking> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "ORDER BY b.created_at DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.error("Error loading all bookings", e);
            throw new RuntimeException("Error loading bookings", e);
        }
        return list;
    }

    public List<Booking> findByStatus(BookingStatus status) {
        List<Booking> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_BASE + "WHERE b.status = ? ORDER BY b.checkin_date")) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) {
            LOGGER.error("Error filtering bookings by status: {}", status, e);
            throw new RuntimeException("Error filtering bookings", e);
        }
        return list;
    }

    public List<Booking> searchByCustomerName(String name) {
        List<Booking> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     SELECT_BASE + "WHERE LOWER(c.name) LIKE ? ORDER BY b.created_at DESC")) {
            ps.setString(1, "%" + name.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) {
            LOGGER.error("Error searching bookings by customer name: {}", name, e);
            throw new RuntimeException("Error searching bookings", e);
        }
        return list;
    }

    public Optional<Booking> findById(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE b.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding booking by ID: {}", id, e);
            throw new RuntimeException("Error finding booking", e);
        }
        return Optional.empty();
    }

    public Booking save(Booking booking) {
        String sql = "INSERT INTO bookings (booking_code, room_id, customer_id, checkin_date, " +
                     "checkout_date, status, total_price, notes, created_by) " +
                     "VALUES (?,?,?,?,?,?,?,?,?) RETURNING id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, booking.getBookingCode());
            ps.setInt(2, booking.getRoom().getId());
            ps.setInt(3, booking.getCustomer().getId());
            ps.setDate(4, Date.valueOf(booking.getCheckinDate()));
            ps.setDate(5, Date.valueOf(booking.getCheckoutDate()));
            ps.setString(6, booking.getStatus().name());
            ps.setBigDecimal(7, booking.getTotalPrice());
            ps.setString(8, booking.getNotes());
            ps.setObject(9, booking.getCreatedBy() != null ? booking.getCreatedBy().getId() : null);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    booking.setId(rs.getInt(1));
                    LOGGER.info("Booking saved successfully with ID: {} and Code: {}", booking.getId(), booking.getBookingCode());
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error saving booking: {}", booking.getBookingCode(), e);
            throw new RuntimeException("Error saving booking", e);
        }
        return booking;
    }

    public void updateStatus(int bookingId, BookingStatus status) {
        String sql = "UPDATE bookings SET status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name()); ps.setInt(2, bookingId); ps.executeUpdate();
            LOGGER.info("Booking ID: {} status updated to: {}", bookingId, status);
        } catch (SQLException e) {
            LOGGER.error("Error updating status for booking ID: {}", bookingId, e);
            throw new RuntimeException("Error updating booking status", e);
        }
    }

    public void update(Booking booking) {
        String sql = "UPDATE bookings SET room_id=?, customer_id=?, checkin_date=?, " +
                     "checkout_date=?, status=?, total_price=?, notes=?, " +
                     "updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, booking.getRoom().getId());
            ps.setInt(2, booking.getCustomer().getId());
            ps.setDate(3, Date.valueOf(booking.getCheckinDate()));
            ps.setDate(4, Date.valueOf(booking.getCheckoutDate()));
            ps.setString(5, booking.getStatus().name());
            ps.setBigDecimal(6, booking.getTotalPrice());
            ps.setString(7, booking.getNotes());
            ps.setInt(8, booking.getId());
            ps.executeUpdate();
            LOGGER.info("Booking ID: {} updated successfully.", booking.getId());
        } catch (SQLException e) {
            LOGGER.error("Error updating booking ID: {}", booking.getId(), e);
            throw new RuntimeException("Error updating booking", e);
        }
    }

    public void delete(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM bookings WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
            LOGGER.info("Booking ID: {} deleted successfully.", id);
        } catch (SQLException e) {
            LOGGER.error("Error deleting booking ID: {}", id, e);
            throw new RuntimeException("Error deleting booking", e);
        }
    }

    public int countByStatus(BookingStatus status) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM bookings WHERE status=?")) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.error("Error counting bookings by status: {}", status, e);
            throw new RuntimeException("Error counting bookings", e);
        }
        return 0;
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setBookingCode(rs.getString("booking_code"));
        b.setCheckinDate(rs.getDate("checkin_date").toLocalDate());
        b.setCheckoutDate(rs.getDate("checkout_date").toLocalDate());
        b.setStatus(BookingStatus.valueOf(rs.getString("status")));
        b.setTotalPrice(rs.getBigDecimal("total_price"));
        b.setNotes(rs.getString("notes"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) b.setCreatedAt(ca.toLocalDateTime());

        Room room = new Room();
        room.setId(rs.getInt("r_id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setFloor(rs.getInt("floor"));
        room.setPricePerNight(rs.getBigDecimal("r_price"));
        room.setStatus(RoomStatus.valueOf(rs.getString("r_status")));
        room.setDescription(rs.getString("r_desc"));
        RoomType rt = new RoomType();
        rt.setId(rs.getInt("rt_id"));
        rt.setTypeName(rs.getString("type_name"));
        rt.setBasePrice(rs.getBigDecimal("base_price"));
        room.setRoomType(rt);
        b.setRoom(room);

        Customer cust = new Customer();
        cust.setId(rs.getInt("c_id"));
        cust.setName(rs.getString("c_name"));
        cust.setPhone(rs.getString("phone"));
        cust.setEmail(rs.getString("email"));
        b.setCustomer(cust);

        return b;
    }
}
