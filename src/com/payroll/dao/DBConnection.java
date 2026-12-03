package com.payroll.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/smart_payroll_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "Arun@2006";

    private static String url = DEFAULT_URL;
    private static String username = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found in WEB-INF/lib.", e);
        }

        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                url = props.getProperty("db.url", DEFAULT_URL).trim();
                username = props.getProperty("db.username", DEFAULT_USER).trim();
                password = props.getProperty("db.password", DEFAULT_PASSWORD);
            }
        } catch (IOException e) {
            // Fall back to defaults if db.properties cannot be read
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
