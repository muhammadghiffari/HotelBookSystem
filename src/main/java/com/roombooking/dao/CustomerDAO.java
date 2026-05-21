package com.roombooking.dao;

import com.roombooking.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomerDAO extends BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerDAO.class);

    private static final String SELECT_BASE =
        "SELECT id, name, phone, email, id_card_number, address, created_at, updated_at FROM customers ";

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            LOGGER.error("Error loading all customers", e);
            throw new RuntimeException("Error loading customers", e);
        }
        return list;
    }

    public List<Customer> search(String keyword) {
        String sql = SELECT_BASE + "WHERE LOWER(name) LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY name";
        List<Customer> list = new ArrayList<>();
        String kw = "%" + keyword.toLowerCase() + "%";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        } catch (SQLException e) {
            LOGGER.error("Error searching customers with keyword: {}", keyword, e);
            throw new RuntimeException("Error searching customers", e);
        }
        return list;
    }

    public Optional<Customer> findById(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + "WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.error("Error finding customer by ID: {}", id, e);
            throw new RuntimeException("Error finding customer", e);
        }
        return Optional.empty();
    }

    public Customer save(Customer customer) {
        String sql = "INSERT INTO customers (name, phone, email, id_card_number, address) " +
                     "VALUES (?,?,?,?,?) RETURNING id";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getIdCardNumber());
            ps.setString(5, customer.getAddress());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customer.setId(rs.getInt(1));
                    LOGGER.info("Customer saved successfully with ID: {} and Name: {}", customer.getId(), customer.getName());
                }
            }
        } catch (SQLException e) {
            LOGGER.error("Error saving customer: {}", customer.getName(), e);
            throw new RuntimeException("Error saving customer", e);
        }
        return customer;
    }

    public void update(Customer customer) {
        String sql = "UPDATE customers SET name=?, phone=?, email=?, id_card_number=?, " +
                     "address=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getIdCardNumber());
            ps.setString(5, customer.getAddress());
            ps.setInt(6, customer.getId());
            ps.executeUpdate();
            LOGGER.info("Customer ID: {} updated successfully.", customer.getId());
        } catch (SQLException e) {
            LOGGER.error("Error updating customer ID: {}", customer.getId(), e);
            throw new RuntimeException("Error updating customer", e);
        }
    }

    public void delete(int id) {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM customers WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
            LOGGER.info("Customer ID: {} deleted successfully.", id);
        } catch (SQLException e) {
            LOGGER.error("Error deleting customer ID: {}", id, e);
            throw new RuntimeException("Error deleting customer", e);
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setIdCardNumber(rs.getString("id_card_number"));
        c.setAddress(rs.getString("address"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) c.setCreatedAt(ca.toLocalDateTime());
        return c;
    }
}
