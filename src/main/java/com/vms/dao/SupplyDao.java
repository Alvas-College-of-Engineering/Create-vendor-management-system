package com.vms.dao;

import com.vms.model.Supply;
import com.vms.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplyDao {
    public void addSupply(Supply supply) throws SQLException {
        String sql = "INSERT INTO supplies(vendor_id, item_name, quantity, unit_price, supply_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supply.getVendorId());
            statement.setString(2, supply.getItemName());
            statement.setInt(3, supply.getQuantity());
            statement.setBigDecimal(4, supply.getUnitPrice());
            statement.setDate(5, Date.valueOf(supply.getSupplyDate()));
            statement.executeUpdate();
        }
    }

    public List<Supply> getSuppliesByVendorId(int vendorId) throws SQLException {
        List<Supply> supplies = new ArrayList<>();
        String sql = """
                SELECT id, vendor_id, item_name, quantity, unit_price, supply_date
                FROM supplies
                WHERE vendor_id = ?
                ORDER BY supply_date DESC, id DESC
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vendorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    supplies.add(mapRow(resultSet));
                }
            }
        }
        return supplies;
    }

    public BigDecimal getTotalSupplyValueByVendorId(int vendorId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity * unit_price), 0) AS total FROM supplies WHERE vendor_id = ?";
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vendorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("total");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    private Supply mapRow(ResultSet resultSet) throws SQLException {
        return new Supply(
                resultSet.getInt("id"),
                resultSet.getInt("vendor_id"),
                resultSet.getString("item_name"),
                resultSet.getInt("quantity"),
                resultSet.getBigDecimal("unit_price"),
                resultSet.getDate("supply_date").toLocalDate());
    }
}
