package banksampah.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pengatur koneksi JDBC ke MySQL.
 * Sesuaikan USER / PASSWORD dengan MySQL kamu (default XAMPP: root tanpa password).
 */
public final class Koneksi {

    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/bank_sampah_db?serverTimezone=Asia/Jakarta");
    private static final String USER = System.getProperty("db.user", "root");
    private static final String PASSWORD = System.getProperty("db.pass", "");

    private Koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
