package com.roombooking.dao;

import com.roombooking.model.RoomType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoomTypeDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(RoomTypeDAO.class);

    public List<RoomType> findAll() {
        List<RoomType> list = new ArrayList<>();
        String sql = "SELECT id, type_name, description, base_price FROM room_types ORDER BY id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.error("Error loading all room types", e);
            throw new RuntimeException("Error loading room types", e);
        }
        return list;
    }

    private RoomType mapRow(ResultSet rs) throws SQLException {
        return new RoomType(
            rs.getInt("id"),
            rs.getString("type_name"),
            rs.getString("description"),
            rs.getBigDecimal("base_price")
        );
    }
}
