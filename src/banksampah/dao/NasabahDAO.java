package banksampah.dao;

import banksampah.db.Koneksi;
import banksampah.model.Nasabah;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

/** CRUD tabel nasabah. Hasil query disimpan di ArrayList<Nasabah>. */
public class NasabahDAO {

    public void tambah(Nasabah n) throws SQLException {
        String sql = "INSERT INTO nasabah (kode, nama, no_hp, alamat, tanggal_daftar) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, n.getKode());
            ps.setString(2, n.getNama());
            ps.setString(3, n.getNoHp());
            ps.setString(4, n.getAlamat());
            ps.setTimestamp(5, Timestamp.valueOf(n.getTanggalDaftar()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) n.setId(rs.getInt(1));
            }
        }
    }

    public String buatKodeBaru() throws SQLException {
        return KodeOtomatis.buat("nasabah", "NSB");
    }

    /** READ: semua nasabah, atau yang cocok dengan kata kunci (kode / nama / HP / alamat). */
    public ArrayList<Nasabah> cari(String keyword) throws SQLException {
        String sql = "SELECT * FROM nasabah WHERE kode LIKE ? OR nama LIKE ? OR no_hp LIKE ? OR alamat LIKE ? "
                + "ORDER BY id";
        ArrayList<Nasabah> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Nasabah n = new Nasabah(rs.getString("kode"), rs.getString("nama"),
                            rs.getString("no_hp"), rs.getString("alamat"));
                    n.setId(rs.getInt("id"));
                    n.setTanggalDaftar(rs.getTimestamp("tanggal_daftar").toLocalDateTime());
                    hasil.add(n);
                }
            }
        }
        return hasil;
    }

    public ArrayList<Nasabah> semua() throws SQLException {
        return cari("");
    }

    public void ubah(Nasabah n) throws SQLException {
        String sql = "UPDATE nasabah SET nama=?, no_hp=?, alamat=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getNama());
            ps.setString(2, n.getNoHp());
            ps.setString(3, n.getAlamat());
            ps.setInt(4, n.getId());
            ps.executeUpdate();
        }
    }

    /** DELETE: setoran & penarikan milik nasabah ikut terhapus (ON DELETE CASCADE). */
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM nasabah WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
