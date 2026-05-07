package com.vms.dao;

import com.vms.model.VendorTransaction;
import com.vms.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VendorTransactionDao {
    public void addTransaction(VendorTransaction transaction) throws SQLException {
        String sql = """
                INSERT INTO vendor_transactions(vendor_id, transaction_type, amount, transaction_date, notes)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, transaction.getVendorId());
            statement.setString(2, transaction.getTransactionType());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setDate(4, Date.valueOf(transaction.getTransactionDate()));
            statement.setString(5, transaction.getNotes());
            statement.executeUpdate();
        }
    }

    public List<VendorTransaction> getTransactionsByVendorId(int vendorId) throws SQLException {
        List<VendorTransaction> transactions = new ArrayList<>();
        String sql = """
                SELECT id, vendor_id, transaction_type, amount, transaction_date, notes
                FROM vendor_transactions
                WHERE vendor_id = ?
                ORDER BY transaction_date DESC, id DESC
                """;
        try (Connection connection = DatabaseUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vendorId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(mapRow(resultSet));
                }
            }
        }
        return transactions;
    }

    public BigDecimal getTotalTransactionsByVendorId(int vendorId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM vendor_transactions WHERE vendor_id = ?";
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

    private VendorTransaction mapRow(ResultSet resultSet) throws SQLException {
        return new VendorTransaction(
                resultSet.getInt("id"),
                resultSet.getInt("vendor_id"),
                resultSet.getString("transaction_type"),
                resultSet.getBigDecimal("amount"),
                resultSet.getDate("transaction_date").toLocalDate(),
                resultSet.getString("notes"));
    }
}
