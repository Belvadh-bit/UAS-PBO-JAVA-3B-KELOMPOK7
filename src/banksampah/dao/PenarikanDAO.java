package banksampah.dao;

import banksampah.db.Koneksi;
import banksampah.model.Penarikan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

/** CRUD tabel penarikan (penukaran poin). */
public class PenarikanDAO {

    private static final String SELECT = "SELECT p.*, n.nama, n.kode AS kode_nasabah "
            + "FROM penarikan p JOIN nasabah n ON n.id = p.nasabah_id ";

    public void tambah(Penarikan p) throws SQLException {
        String sql = "INSERT INTO penarikan (kode, nasabah_id, jenis, jumlah_poin, nilai_rupiah, tanggal, catatan) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getKode());
            isiParameter(ps, p, 2);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        }
    }

    public String buatKodeBaru() throws SQLException {
        return KodeOtomatis.buat("penarikan", "TKR");
    }

    /**
     * READ + filter.
     * @param keyword dicocokkan ke kode penukaran atau nama/kode nasabah
     * @param jenis   jenis penukaran tertentu atau null untuk semua
     */
    public ArrayList<Penarikan> cari(String keyword, Penarikan.JenisPenukaran jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE (p.kode LIKE ? OR n.nama LIKE ? OR n.kode LIKE ?)");
        if (jenis != null) sql.append(" AND p.jenis = ?");
        sql.append(" ORDER BY p.tanggal DESC, p.id DESC");

        ArrayList<Penarikan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 3; i++) ps.setString(i, pola);
            if (jenis != null) ps.setString(4, jenis.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penarikan p = new Penarikan(rs.getString("kode"), rs.getInt("nasabah_id"),
                            Penarikan.JenisPenukaran.valueOf(rs.getString("jenis")), rs.getInt("jumlah_poin"));
                    p.setId(rs.getInt("id"));
                    p.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                    p.setCatatan(rs.getString("catatan"));
                    p.setNamaNasabah(rs.getString("nama"));
                    p.setKodeNasabah(rs.getString("kode_nasabah"));
                    hasil.add(p);
                }
            }
        }
        return hasil;
    }

    public ArrayList<Penarikan> semua() throws SQLException {
        return cari("", null);
    }

    public void ubah(Penarikan p) throws SQLException {
        String sql = "UPDATE penarikan SET nasabah_id=?, jenis=?, jumlah_poin=?, nilai_rupiah=?, tanggal=?, "
                + "catatan=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, p, 1);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM penarikan WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Penarikan p, int awal) throws SQLException {
        ps.setInt(awal, p.getNasabahId());
        ps.setString(awal + 1, p.getJenis().name());
        ps.setInt(awal + 2, p.getJumlahPoin());
        ps.setDouble(awal + 3, p.getNilaiRupiah());
        ps.setTimestamp(awal + 4, Timestamp.valueOf(p.getTanggal()));
        ps.setString(awal + 5, p.getCatatan());
    }
}
