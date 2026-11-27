package com.kozzy.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection: Singleton koneksi JDBC ke MySQL (kozzy_db).
 * Menggunakan satu koneksi bersama agar query cepat dan tidak membebani UI.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;

    public static final String DB_NAME = "kozzy_db";
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta"
            + "&connectTimeout=400&socketTimeout=1500";
    private static final String USER = "root";
    private static final String PASS = "";

    private Connection sharedConnection;
    private boolean checkedOnce = false;
    private boolean connected = false;
    private String lastErrorMessage = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseConnection] Driver MySQL JDBC tidak ditemukan: " + e.getMessage());
        }
    }

    private DatabaseConnection() {}

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Mengembalikan koneksi bersama yang masih aktif. Jangan ditutup oleh pemanggil.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (sharedConnection == null || sharedConnection.isClosed()) {
            try {
                sharedConnection = DriverManager.getConnection(URL, USER, PASS);
                connected = true;
                checkedOnce = true;
                lastErrorMessage = "";
            } catch (SQLException e) {
                markDisconnected(e.getMessage());
                throw e;
            }
        }
        return sharedConnection;
    }

    public synchronized boolean isConnected() {
        if (!checkedOnce) {
            reconnect();
        }
        return connected;
    }

    /**
     * Mencoba menghubungkan ulang ke MySQL secara eksplisit.
     */
    public synchronized boolean reconnect() {
        closeQuietly();
        checkedOnce = true;
        try {
            sharedConnection = DriverManager.getConnection(URL, USER, PASS);
            connected = (sharedConnection != null && !sharedConnection.isClosed());
            if (connected) {
                lastErrorMessage = "";
            }
        } catch (SQLException e) {
            connected = false;
            lastErrorMessage = e.getMessage();
        }
        return connected;
    }

    public synchronized void markDisconnected(String reason) {
        connected = false;
        checkedOnce = true;
        if (reason != null && !reason.isEmpty()) {
            lastErrorMessage = reason;
        }
        closeQuietly();
    }

    private void closeQuietly() {
        if (sharedConnection != null) {
            try {
                sharedConnection.close();
            } catch (SQLException ignored) {
            }
            sharedConnection = null;
        }
    }

    public static boolean checkConnection() {
        return getInstance().isConnected();
    }

    public static boolean checkConnection(boolean force) {
        return force ? getInstance().reconnect() : getInstance().isConnected();
    }

    public String getLastErrorMessage() {
        return lastErrorMessage != null ? lastErrorMessage : "";
    }
}
