package com.codegym.rental.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Quản lý cấu hình và tạo kết nối JDBC tới MySQL Server 8.0.
 */
public final class DBConnection {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/boarding_house_db?useUnicode=true&characterEncoding=UTF-8"
                    + "&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true&useSSL=false";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Không thể đọc tệp cấu hình " + PROPERTIES_FILE + ": " + e.getMessage());
        }

        URL = resolveConfig("DB_URL", props.getProperty("db.url"), DEFAULT_URL);
        USERNAME = resolveConfig("DB_USERNAME", props.getProperty("db.username"), DEFAULT_USERNAME);
        PASSWORD = resolveConfig("DB_PASSWORD", props.getProperty("db.password"), DEFAULT_PASSWORD);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Không tìm thấy MySQL JDBC Driver: " + e.getMessage());
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    private static String resolveConfig(String envKey, String propValue, String defaultValue) {
        String envValue = System.getenv(envKey);
        if (envValue != null) {
            return envValue;
        }
        return propValue != null ? propValue.trim() : defaultValue;
    }
}
