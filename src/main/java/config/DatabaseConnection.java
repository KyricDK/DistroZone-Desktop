package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DatabaseConnection {
    
    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;
    
    // Konfigurasi database
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "distrozone_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    private static final String DB_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME;
    
    /**
     * Private constructor untuk implementasi Singleton
     */
    private DatabaseConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Buat koneksi dengan properti tambahan
            connection = DriverManager.getConnection(
                DB_URL + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Jakarta",
                DB_USER,
                DB_PASS
            );
            
            System.out.println("✅ Koneksi database berhasil!");
            
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver tidak ditemukan!");
            System.err.println("Download: https://dev.mysql.com/downloads/connector/j/");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Gagal koneksi ke database!");
            System.err.println("Pastikan MySQL berjalan dan konfigurasi benar");
            e.printStackTrace();
        }
    }
    
    /**
     * Mendapatkan instance DatabaseConnection (Singleton)
     * @return Instance DatabaseConnection
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
    
    /**
     * Mendapatkan objek Connection
     * @return Connection object
     */
    public Connection getConnection() {
        try {
            // Cek apakah koneksi masih valid
            if (connection == null || connection.isClosed()) {
                // Buat koneksi baru jika tertutup
                connection = DriverManager.getConnection(
                    DB_URL + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Jakarta",
                    DB_USER,
                    DB_PASS
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Error mendapatkan koneksi database!");
            e.printStackTrace();
        }
        return connection;
    }
    
    /**
     * Menutup koneksi database
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Koneksi database ditutup");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error menutup koneksi database!");
            e.printStackTrace();
        }
    }
    
    /**
     * Test koneksi database
     */
    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}