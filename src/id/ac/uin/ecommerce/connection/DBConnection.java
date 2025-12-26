package id.ac.uin.ecommerce.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/db_ecommerce_desktop";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() {
        try {

            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            return conn;
        } catch (SQLException e) {
            System.out.println("❌Koneksi ke database gagal!");
            System.out.println(" Pesan error: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println("✅Koneksi ke database BERHASIL.");
            try {
                conn.close();
            } catch (SQLException e) {
            }
        } else {
            System.out.println("❌Koneksi ke database GAGAL. Silakan cek konfigurasi.");
        }
    }
}
