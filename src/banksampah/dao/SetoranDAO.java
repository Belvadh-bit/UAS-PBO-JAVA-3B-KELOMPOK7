package banksampah.dao;

import banksampah.db.Koneksi;
import banksampah.model.KategoriSampah;
import banksampah.model.Setoran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

/** CRUD tabel setoran (pencatatan penimbangan sampah). */
public class SetoranDAO {

    private static final String SELECT = "SELECT s.*, n.nama, n.kode AS kode_nasabah "
            + "FROM setoran s JOIN nasabah n ON n.id = s.nasabah_id ";

    public void tambah(Setoran s) throws SQLException {
        String sql = "INSERT INTO setoran (kode, nasabah_id, kategori, jenis, berat_kg, bersih, poin, tanggal, catatan) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getKode());
            isiParameter(ps, s, 2);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) s.setId(rs.getInt(1));
            }
        }
    }

    public String buatKodeBaru() throws SQLException {
        return KodeOtomatis.buat("setoran", "STR");
    }

    /**
     * READ + filter.
     * @param keyword  dicocokkan ke kode setoran, nama/kode nasabah, atau jenis sampah
     * @param kategori "PLASTIK"/"KERTAS"/"LOGAM" atau null untuk semua
     */
    public ArrayList<Setoran> cari(String keyword, String kategori) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT
                + "WHERE (s.kode LIKE ? OR n.nama LIKE ? OR n.kode LIKE ? OR s.jenis LIKE ?)");
        if (kategori != null) sql.append(" AND s.kategori = ?");
        sql.append(" ORDER BY s.tanggal DESC, s.id DESC");

        ArrayList<Setoran> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, pola);
            if (kategori != null) ps.setString(5, kategori);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    public ArrayList<Setoran> semua() throws SQLException {
        return cari("", null);
    }

    public void ubah(Setoran s) throws SQLException {
        String sql = "UPDATE setoran SET nasabah_id=?, kategori=?, jenis=?, berat_kg=?, bersih=?, poin=?, "
                + "tanggal=?, catatan=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, s, 1);
            ps.setInt(9, s.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM setoran WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Isi 8 parameter berurutan mulai dari indeks 'awal'. */
    private void isiParameter(PreparedStatement ps, Setoran s, int awal) throws SQLException {
        KategoriSampah k = s.getSampah();
        ps.setInt(awal, s.getNasabahId());
        ps.setString(awal + 1, k.getKode());
        ps.setString(awal + 2, k.getJenis());
        ps.setDouble(awal + 3, k.getBeratKg());
        ps.setBoolean(awal + 4, k.isBersih());
        ps.setInt(awal + 5, s.getPerubahanPoin());       // polymorphism -> konversiPoin()
        ps.setTimestamp(awal + 6, Timestamp.valueOf(s.getTanggal()));
        ps.setString(awal + 7, s.getCatatan());
    }

    private Setoran petakan(ResultSet rs) throws SQLException {
        KategoriSampah k = KategoriSampah.buat(rs.getString("kategori"), rs.getString("jenis"),
                rs.getDouble("berat_kg"), rs.getBoolean("bersih"));
        Setoran s = new Setoran(rs.getString("kode"), rs.getInt("nasabah_id"), k);
        s.setId(rs.getInt("id"));
        s.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
        s.setCatatan(rs.getString("catatan"));
        s.setNamaNasabah(rs.getString("nama"));
        s.setKodeNasabah(rs.getString("kode_nasabah"));
        return s;
    }
}
