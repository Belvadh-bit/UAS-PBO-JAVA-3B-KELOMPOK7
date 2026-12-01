package banksampah.model;

import java.time.LocalDateTime;

/**
 * ABSTRACTION: kelas induk abstrak untuk semua transaksi bank sampah.
 * Turunannya: Setoran (poin bertambah) dan Penarikan (poin berkurang).
 */
public abstract class Transaksi {

    private int id;
    private String kode;
    private int nasabahId;
    private String namaNasabah;   // hasil JOIN, untuk tampilan
    private String kodeNasabah;   // hasil JOIN, untuk tampilan
    private LocalDateTime tanggal;
    private String catatan;

    protected Transaksi(String kode, int nasabahId) {
        setKode(kode);
        setNasabahId(nasabahId);
        this.tanggal = LocalDateTime.now();
    }

    /** "Setoran" atau "Penukaran". */
    public abstract String getJenisTransaksi();

    /** Perubahan saldo: positif untuk setoran, negatif untuk penarikan. */
    public abstract int getPerubahanPoin();

    /** Keterangan singkat untuk riwayat, mis. "Plastik • Botol PET • 3.50 kg". */
    public abstract String getKeterangan();

    // ===================== Getter & Setter =====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKode() { return kode; }
    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode transaksi tidak boleh kosong.");
        }
        this.kode = kode.trim();
    }

    public int getNasabahId() { return nasabahId; }
    public void setNasabahId(int nasabahId) {
        if (nasabahId <= 0) {
            throw new IllegalArgumentException("Nasabah wajib dipilih.");
        }
        this.nasabahId = nasabahId;
    }

    public String getNamaNasabah() { return namaNasabah; }
    public void setNamaNasabah(String namaNasabah) { this.namaNasabah = namaNasabah; }

    public String getKodeNasabah() { return kodeNasabah; }
    public void setKodeNasabah(String kodeNasabah) { this.kodeNasabah = kodeNasabah; }

    public LocalDateTime getTanggal() { return tanggal; }
    public void setTanggal(LocalDateTime tanggal) { this.tanggal = tanggal; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) {
        this.catatan = (catatan == null || catatan.trim().isEmpty()) ? null : catatan.trim();
    }
}
