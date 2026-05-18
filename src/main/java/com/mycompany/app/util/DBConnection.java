package com.mycompany.app.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection{

    //db configuration
    private static final String URL = "jdbc:postgresql://localhost:5432/mini_banking_system";
    private static final String USER = "postgres";
    private static final String PASS = "admin";

    private DBConnection() {
        throw new UnsupportedOperationException("This is a utility class and cannot be initiated");
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        }
        catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver missing from classpath.", e);
        }
    }
}