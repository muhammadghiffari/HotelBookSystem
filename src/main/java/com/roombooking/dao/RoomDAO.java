package com.roombooking.dao;

import com.roombooking.model.Room;
import com.roombooking.model.RoomType;
import com.roombooking.model.enums.RoomStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoomDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(RoomDAO.class);

    private static final String SELECT_BASE =
        "SELECT r.id, r.room_number, r.floor, r.capacity, r.price_per_night, " +
        "       r.status, r.description, r.created_at, r.updated_at, " +
        "       rt.id AS type_id, rt.type_name, rt.description AS type_desc, rt.base_price " +
        "FROM rooms r " +
        "JOIN room_types rt ON r.room_type_id = rt.id ";

    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "ORDER BY r.room_number");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Room room = mapRow(rs);
                loadAmenities(c, room);
                list.add(room);
            }
        } catch (SQLException e) {
            LOGGER.error("Error loading all rooms", e);
            throw new RuntimeException("Error loading rooms", e);
        }
        return list;
    }

    public List<Room> findAvailable(java.time.LocalDate checkin, java.time.LocalDate checkout) {
        String sql = SELECT_BASE +
            "WHERE r.status = 'AVAILABLE' " +
            "AND r.id NOT IN (" +
            "  SELECT room_id FROM bookings " +
            "  WHERE status NOT IN ('CANCELLED','CHECKED_OUT') " +
            "  AND NOT (checkout_date <= ? OR checkin_date >= ?)" +
            ") ORDER BY r.room_number";
        List<Room> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(checkin));
            ps.setDate(2, Date.valueOf(checkout));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { Room r = mapRow(rs); loadAmenities(c, r); list.add(r); }
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding available rooms for period: {} to {}", checkin, checkout, e);
            throw new RuntimeException("Error finding available rooms", e);
        }
        return list;
    }

    public Optional<Room> findById(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE r.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { Room room = mapRow(rs); loadAmenities(c, room); return Optional.of(room); }
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding room by ID: {}", id, e);
            throw new RuntimeException("Error finding room", e);
        }
        return Optional.empty();
    }

    public Room save(Room room) {
        String sql = "INSERT INTO rooms (room_number, room_type_id, floor, capacity, " +
                     "price_per_night, status, description) " +
                     "VALUES (?,?,?,?,?,?,?) RETURNING id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getRoomType().getId());
            ps.setInt(3, room.getFloor());
            ps.setInt(4, room.getCapacity());
            ps.setBigDecimal(5, room.getPricePerNight());
            ps.setString(6, room.getStatus().name());
            ps.setString(7, room.getDescription());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    room.setId(rs.getInt(1));
                    saveAmenities(c, room);
                    LOGGER.info("Room saved successfully with ID: {} and Number: {}", room.getId(), room.getRoomNumber());
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error saving room: {}", room.getRoomNumber(), e);
            throw new RuntimeException("Error saving room", e);
        }
        return room;
    }

    public void update(Room room) {
        String sql = "UPDATE rooms SET room_number=?, room_type_id=?, floor=?, capacity=?, " +
                     "price_per_night=?, status=?, description=?, updated_at=CURRENT_TIMESTAMP " +
                     "WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getRoomType().getId());
            ps.setInt(3, room.getFloor());
            ps.setInt(4, room.getCapacity());
            ps.setBigDecimal(5, room.getPricePerNight());
            ps.setString(6, room.getStatus().name());
            ps.setString(7, room.getDescription());
            ps.setInt(8, room.getId());
            ps.executeUpdate();
            // Re-sync amenities
            try (PreparedStatement del = c.prepareStatement(
                    "DELETE FROM room_amenities WHERE room_id=?")) {
                del.setInt(1, room.getId()); del.executeUpdate();
            }
            saveAmenities(c, room);
            LOGGER.info("Room ID: {} updated successfully.", room.getId());
        } catch (SQLException e) {
            LOGGER.error("Error updating room ID: {}", room.getId(), e);
            throw new RuntimeException("Error updating room", e);
        }
    }

    public void delete(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM rooms WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
            LOGGER.info("Room ID: {} deleted successfully.", id);
        } catch (SQLException e) {
            LOGGER.error("Error deleting room ID: {}", id, e);
            throw new RuntimeException("Error deleting room", e);
        }
    }

    public void updateStatus(int roomId, RoomStatus status) {
        String sql = "UPDATE rooms SET status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name()); ps.setInt(2, roomId); ps.executeUpdate();
            LOGGER.info("Room ID: {} status updated to: {}", roomId, status);
        } catch (SQLException e) {
            LOGGER.error("Error updating status for room ID: {}", roomId, e);
            throw new RuntimeException("Error updating room status", e);
        }
    }

    private void loadAmenities(Connection c, Room room) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT amenity FROM room_amenities WHERE room_id=? ORDER BY amenity")) {
            ps.setInt(1, room.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) room.getAmenities().add(rs.getString("amenity"));
            }
        }
    }

    private void saveAmenities(Connection c, Room room) throws SQLException {
        if (room.getAmenities() == null || room.getAmenities().isEmpty()) return;
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO room_amenities (room_id, amenity) VALUES (?,?)")) {
            for (String a : room.getAmenities()) {
                ps.setInt(1, room.getId()); ps.setString(2, a); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getInt("id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setFloor(rs.getInt("floor"));
        room.setCapacity(rs.getInt("capacity"));
        room.setPricePerNight(rs.getBigDecimal("price_per_night"));
        room.setStatus(RoomStatus.valueOf(rs.getString("status")));
        room.setDescription(rs.getString("description"));

        RoomType rt = new RoomType();
        rt.setId(rs.getInt("type_id"));
        rt.setTypeName(rs.getString("type_name"));
        rt.setDescription(rs.getString("type_desc"));
        rt.setBasePrice(rs.getBigDecimal("base_price"));
        room.setRoomType(rt);

        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) room.setCreatedAt(ca.toLocalDateTime());
        return room;
    }
}
