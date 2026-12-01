package banksampah.dao;

import banksampah.db.Koneksi;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Pembuat kode otomatis, mis. NSB-0007, STR-0013, TKR-0004. */
final class KodeOtomatis {

    private KodeOtomatis() {
    }

    static String buat(String tabel, String awalan) throws SQLException {
        // nama tabel hanya dari kode program (bukan input user), jadi aman disambung ke SQL
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM " + tabel;
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return String.format("%s-%04d", awalan, rs.getInt(1));
        }
    }
}
