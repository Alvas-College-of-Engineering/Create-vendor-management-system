package com.vms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseUtil {
    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://localhost:3306/vendor_mgmt?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_DB_USER = "vms_user";
    private static final String DEFAULT_DB_PASSWORD = "vms_password";

    private static final String CREATE_VENDORS_TABLE = """
            CREATE TABLE IF NOT EXISTS vendors (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(120) NOT NULL,
                contact_person VARCHAR(120),
                email VARCHAR(120),
                phone VARCHAR(40),
                address VARCHAR(255),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
            ) ENGINE=InnoDB
            """;

    private static final String CREATE_SUPPLIES_TABLE = """
            CREATE TABLE IF NOT EXISTS supplies (
                id INT AUTO_INCREMENT PRIMARY KEY,
                vendor_id INT NOT NULL,
                item_name VARCHAR(120) NOT NULL,
                quantity INT NOT NULL,
                unit_price DECIMAL(12, 2) NOT NULL,
                supply_date DATE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_supplies_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE CASCADE
            ) ENGINE=InnoDB
            """;

    private static final String CREATE_TRANSACTIONS_TABLE = """
            CREATE TABLE IF NOT EXISTS vendor_transactions (
                id INT AUTO_INCREMENT PRIMARY KEY,
                vendor_id INT NOT NULL,
                transaction_type VARCHAR(40) NOT NULL,
                amount DECIMAL(12, 2) NOT NULL,
                transaction_date DATE NOT NULL,
                notes VARCHAR(255),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_transactions_vendor FOREIGN KEY (vendor_id) REFERENCES vendors(id) ON DELETE CASCADE
            ) ENGINE=InnoDB
            """;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("MySQL JDBC driver is not available", ex);
        }
    }

    private DatabaseUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl(), dbUser(), dbPassword());
    }

    public static void initializeSchema() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_VENDORS_TABLE);
            statement.executeUpdate(CREATE_SUPPLIES_TABLE);
            statement.executeUpdate(CREATE_TRANSACTIONS_TABLE);
        }
    }

    private static String dbUrl() {
        return getenvOrDefault("DB_URL", DEFAULT_DB_URL);
    }

    private static String dbUser() {
        return getenvOrDefault("DB_USER", DEFAULT_DB_USER);
    }

    private static String dbPassword() {
        return getenvOrDefault("DB_PASSWORD", DEFAULT_DB_PASSWORD);
    }

    private static String getenvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
