package com.vms.dao;

import com.vms.model.Vendor;
import com.vms.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VendorDao {
    public int createVendor(Vendor vendor) throws SQLException {
        String sql = "INSERT INTO vendors(name, contact_person, email, phone, address) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, vendor.getName());
            statement.setString(2, vendor.getContactPerson());
            statement.setString(3, vendor.getEmail());
            statement.setString(4, vendor.getPhone());
            statement.setString(5, vendor.getAddress());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to create vendor");
    }

    public boolean updateVendor(Vendor vendor) throws SQLException {
        String sql = "UPDATE vendors SET name=?, contact_person=?, email=?, phone=?, address=? WHERE id=?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, vendor.getName());
            statement.setString(2, vendor.getContactPerson());
            statement.setString(3, vendor.getEmail());
            statement.setString(4, vendor.getPhone());
            statement.setString(5, vendor.getAddress());
            statement.setInt(6, vendor.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public Vendor getVendorById(int vendorId) throws SQLException {
        String sql = "SELECT id, name, contact_person, email, phone, address FROM vendors WHERE id = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vendorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }
        return null;
    }

    public List<Vendor> getAllVendors() throws SQLException {
        List<Vendor> vendors = new ArrayList<>();
        String sql = "SELECT id, name, contact_person, email, phone, address FROM vendors ORDER BY name ASC";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                vendors.add(mapRow(resultSet));
            }
        }
        return vendors;
    }

    private Vendor mapRow(ResultSet resultSet) throws SQLException {
        return new Vendor(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("contact_person"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("address"));
    }
}
