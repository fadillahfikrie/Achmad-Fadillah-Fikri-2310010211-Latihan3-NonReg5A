package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:contacts.db";
    private static Connection connection = null;

    // Fungsi untuk mendapatkan koneksi aktif
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
                System.out.println("✅ Koneksi SQLite berhasil dibuka.");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQLite tidak ditemukan: " + e.getMessage());
        }
        return connection;
    }

    // Jangan langsung menutup connection di sini
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Koneksi SQLite ditutup.");
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
