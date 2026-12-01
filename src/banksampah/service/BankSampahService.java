package banksampah.service;

import banksampah.dao.NasabahDAO;
import banksampah.dao.PenarikanDAO;
import banksampah.dao.SetoranDAO;
import banksampah.model.Nasabah;
import banksampah.model.Penarikan;
import banksampah.model.Setoran;
import banksampah.model.Transaksi;
import banksampah.util.Pasangan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * Logika bisnis bank sampah: akumulasi saldo poin, validasi, rekap, dan riwayat transaksi.
 *
 * Java Collections Framework yang dipakai di kelas ini:
 *  - ArrayList  : daftar nasabah / setoran / penarikan dari DAO
 *  - LinkedList : riwayat (mutasi) transaksi hasil penggabungan, aktivitas terbaru
 *  - HashMap    : id nasabah -> objek Nasabah, kategori -> rekap berat & poin
 *  - HashSet    : No. HP yang sudah terdaftar, nasabah yang aktif menyetor
 *  - for-each & Iterator untuk menelusuri koleksi
 *  - Generic    : Pasangan<Double, Integer>, method generic totalPerubahanPoin()
 */
public class BankSampahService {

    private final NasabahDAO nasabahDAO = new NasabahDAO();
    private final SetoranDAO setoranDAO = new SetoranDAO();
    private final PenarikanDAO penarikanDAO = new PenarikanDAO();

    // =========================================================
    //                 NASABAH + AKUMULASI SALDO
    // =========================================================

    /** Daftar nasabah (sesuai kata kunci) lengkap dengan saldo poin & total setoran. */
    public ArrayList<Nasabah> daftarNasabah(String keyword) throws SQLException {
        ArrayList<Nasabah> daftar = nasabahDAO.cari(keyword);
        hitungSaldo(daftar);
        return daftar;
    }

    /**
     * Akumulasi saldo: HashMap id -> Nasabah supaya setiap transaksi langsung
     * menemukan pemiliknya tanpa mencari satu per satu.
     */
    private void hitungSaldo(ArrayList<Nasabah> daftar) throws SQLException {
        HashMap<Integer, Nasabah> indeks = new HashMap<>();
        for (Nasabah n : daftar) {                       // for-each
            n.resetSaldo();
            indeks.put(n.getId(), n);
        }

        Iterator<Setoran> itSetor = setoranDAO.semua().iterator();   // Iterator
        while (itSetor.hasNext()) {
            Setoran s = itSetor.next();
            Nasabah pemilik = indeks.get(s.getNasabahId());
            if (pemilik != null) {
                pemilik.tambahPoin(s.getPerubahanPoin(), s.getSampah().getBeratKg());
            }
        }
        for (Penarikan p : penarikanDAO.semua()) {
            Nasabah pemilik = indeks.get(p.getNasabahId());
            if (pemilik != null) {
                pemilik.kurangiPoin(p.getJumlahPoin());
            }
        }
    }

    /** Saldo poin satu nasabah saat ini. */
    public int saldo(int nasabahId) throws SQLException {
        for (Nasabah n : daftarNasabah("")) {
            if (n.getId() == nasabahId) return n.getSaldoPoin();
        }
        return 0;
    }

    public String kodeNasabahBaru() throws SQLException {
        return nasabahDAO.buatKodeBaru();
    }

    public void simpanNasabah(Nasabah n, boolean baru) throws SQLException {
        // HashSet: kumpulan No. HP unik yang sudah dipakai nasabah lain
        HashSet<String> hpTerdaftar = new HashSet<>();
        for (Nasabah lain : nasabahDAO.semua()) {
            if (lain.getId() != n.getId()) hpTerdaftar.add(lain.getNoHp());
        }
        if (hpTerdaftar.contains(n.getNoHp())) {
            throw new IllegalArgumentException("No. HP " + n.getNoHp() + " sudah dipakai nasabah lain.");
        }
        if (baru) nasabahDAO.tambah(n);
        else nasabahDAO.ubah(n);
    }

    public void hapusNasabah(Nasabah n) throws SQLException {
        nasabahDAO.hapus(n.getId());
    }

    // =========================================================
    //                         SETORAN
    // =========================================================

    public ArrayList<Setoran> daftarSetoran(String keyword, String kategori) throws SQLException {
        return setoranDAO.cari(keyword, kategori);
    }

    public String kodeSetoranBaru() throws SQLException {
        return setoranDAO.buatKodeBaru();
    }

    /** Simpan setoran baru (lama = null) atau perubahan setoran (lama = data sebelum diedit). */
    public void simpanSetoran(Setoran baru, Setoran lama) throws SQLException {
        if (lama == null) {
            setoranDAO.tambah(baru);
            return;
        }
        // poin setoran lama mungkin sudah ditukar: pastikan saldo tidak jadi minus
        int saldoSetelah = saldo(lama.getNasabahId()) - lama.getPerubahanPoin();
        if (baru.getNasabahId() == lama.getNasabahId()) {
            saldoSetelah += baru.getPerubahanPoin();
        }
        if (saldoSetelah < 0) {
            throw new IllegalArgumentException("Perubahan ditolak: poin setoran ini sudah ditukar nasabah.");
        }
        setoranDAO.ubah(baru);
    }

    public void hapusSetoran(Setoran s) throws SQLException {
        if (saldo(s.getNasabahId()) - s.getPerubahanPoin() < 0) {
            throw new IllegalArgumentException("Tidak bisa dihapus: poin setoran ini sudah ditukar nasabah.");
        }
        setoranDAO.hapus(s.getId());
    }

    // =========================================================
    //                    PENARIKAN / PENUKARAN
    // =========================================================

    public ArrayList<Penarikan> daftarPenarikan(String keyword, Penarikan.JenisPenukaran jenis)
            throws SQLException {
        return penarikanDAO.cari(keyword, jenis);
    }

    public String kodePenarikanBaru() throws SQLException {
        return penarikanDAO.buatKodeBaru();
    }

    /** Poin yang bisa ditukar, termasuk poin penukaran lama jika sedang diedit. */
    public int saldoTersedia(int nasabahId, Penarikan lama) throws SQLException {
        int saldo = saldo(nasabahId);
        if (lama != null && lama.getNasabahId() == nasabahId) {
            saldo += lama.getJumlahPoin();
        }
        return saldo;
    }

    public void simpanPenarikan(Penarikan baru, Penarikan lama) throws SQLException {
        int tersedia = saldoTersedia(baru.getNasabahId(), lama);
        if (baru.getJumlahPoin() > tersedia) {
            throw new IllegalArgumentException("Saldo tidak cukup. Poin tersedia: "
                    + String.format("%,d", tersedia).replace(',', '.'));
        }
        if (lama == null) penarikanDAO.tambah(baru);
        else penarikanDAO.ubah(baru);
    }

    public void hapusPenarikan(Penarikan p) throws SQLException {
        penarikanDAO.hapus(p.getId());
    }

    /**
     * Saldo poin nasabah tepat SESUDAH penukaran ini (untuk struk).
     * Dihitung seperti kolom "Saldo Poin" di dialog mutasi: menelusuri riwayat dari transaksi paling lama.
     */
    public int saldoSetelah(Penarikan p) throws SQLException {
        Iterator<Transaksi> dariLama = riwayatTransaksi(p.getNasabahId()).descendingIterator();
        int berjalan = 0;
        while (dariLama.hasNext()) {
            Transaksi t = dariLama.next();
            berjalan += t.getPerubahanPoin();
            if (t.getKode().equals(p.getKode())) return berjalan;
        }
        return saldo(p.getNasabahId());
    }

    // =========================================================
    //                 REKAP, RIWAYAT & STATISTIK
    // =========================================================

    /**
     * Rekap per kategori: HashMap "PLASTIK"/"KERTAS"/"LOGAM" -> Pasangan(total berat, total poin).
     */
    public HashMap<String, Pasangan<Double, Integer>> rekapKategori() throws SQLException {
        HashMap<String, Pasangan<Double, Integer>> rekap = new HashMap<>();
        rekap.put("PLASTIK", new Pasangan<>(0.0, 0));
        rekap.put("KERTAS", new Pasangan<>(0.0, 0));
        rekap.put("LOGAM", new Pasangan<>(0.0, 0));
        for (Setoran s : setoranDAO.semua()) {
            Pasangan<Double, Integer> p = rekap.get(s.getSampah().getKode());
            p.setKunci(p.getKunci() + s.getSampah().getBeratKg());
            p.setNilai(p.getNilai() + s.getPerubahanPoin());
        }
        return rekap;
    }

    /**
     * Riwayat semua transaksi (setoran + penukaran) urut terbaru.
     * Dua ArrayList yang sudah urut digabung (merge) memakai dua Iterator ke dalam LinkedList.
     * @param nasabahId id nasabah tertentu, atau 0 untuk semua nasabah
     */
    public LinkedList<Transaksi> riwayatTransaksi(int nasabahId) throws SQLException {
        Iterator<Setoran> itS = setoranDAO.semua().iterator();
        Iterator<Penarikan> itP = penarikanDAO.semua().iterator();
        LinkedList<Transaksi> hasil = new LinkedList<>();

        Setoran s = berikutnya(itS, nasabahId);
        Penarikan p = berikutnya(itP, nasabahId);
        while (s != null || p != null) {
            boolean ambilSetoran = p == null
                    || (s != null && !s.getTanggal().isBefore(p.getTanggal()));
            if (ambilSetoran) {
                hasil.addLast(s);
                s = berikutnya(itS, nasabahId);
            } else {
                hasil.addLast(p);
                p = berikutnya(itP, nasabahId);
            }
        }
        return hasil;
    }

    /** Ambil elemen berikutnya dari iterator yang milik nasabah tertentu (0 = semua). */
    private <T extends Transaksi> T berikutnya(Iterator<T> it, int nasabahId) {
        while (it.hasNext()) {
            T t = it.next();
            if (nasabahId == 0 || t.getNasabahId() == nasabahId) return t;
        }
        return null;
    }

    /** N aktivitas terbaru: LinkedList dipotong dari belakang dengan removeLast(). */
    public LinkedList<Transaksi> aktivitasTerbaru(int jumlah) throws SQLException {
        LinkedList<Transaksi> semua = riwayatTransaksi(0);
        while (semua.size() > jumlah) {
            semua.removeLast();
        }
        return semua;
    }

    /** HashSet id nasabah yang menyetor dalam N hari terakhir (otomatis unik). */
    public HashSet<Integer> nasabahAktif(int hari) throws SQLException {
        LocalDateTime batas = LocalDateTime.now().minusDays(hari);
        HashSet<Integer> aktif = new HashSet<>();
        for (Setoran s : setoranDAO.semua()) {
            if (s.getTanggal().isAfter(batas)) aktif.add(s.getNasabahId());
        }
        return aktif;
    }

    /**
     * GENERIC METHOD: bisa menerima ArrayList<Setoran> maupun ArrayList<Penarikan>
     * karena keduanya turunan Transaksi.
     */
    public static <T extends Transaksi> int totalPerubahanPoin(ArrayList<T> daftar) {
        int total = 0;
        for (T t : daftar) {
            total += t.getPerubahanPoin();   // polymorphism
        }
        return total;
    }
}
