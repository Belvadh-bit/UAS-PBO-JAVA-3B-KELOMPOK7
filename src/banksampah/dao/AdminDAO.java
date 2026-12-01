package banksampah.dao;

import banksampah.db.Koneksi;
import banksampah.model.Admin;
import banksampah.util.Keamanan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Akses tabel admin untuk proses login. */
public class AdminDAO {

    /**
     * Cek username + password.
     * @return Admin jika cocok, atau null jika username/password salah
     */
    public Admin login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama_lengkap, salt, password_hash FROM admin WHERE username = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username == null ? "" : username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    // tetap hitung hash supaya waktu respons tidak membocorkan username valid
                    Keamanan.hash("x", password);
                    return null;
                }
                String hashTersimpan = rs.getString("password_hash");
                if (!Keamanan.sama(hashTersimpan, Keamanan.hash(rs.getString("salt"), password))) {
                    return null;
                }
                Admin a = new Admin(rs.getString("username"), rs.getString("nama_lengkap"));
                a.setId(rs.getInt("id"));
                return a;
            }
        }
    }
}
