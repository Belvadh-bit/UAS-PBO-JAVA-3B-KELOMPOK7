package banksampah.model;

import java.time.LocalDateTime;

/**
 * ENCAPSULATION: data warga nasabah bank sampah.
 * Saldo poin tidak bisa di-set sembarangan: hanya lewat tambahPoin() / kurangiPoin()
 * yang memastikan saldo tidak pernah minus.
 */
public class Nasabah {

    private int id;
    private String kode;
    private String nama;
    private String noHp;
    private String alamat;
    private LocalDateTime tanggalDaftar;

    // dihitung dari transaksi (tidak disimpan di tabel nasabah)
    private int saldoPoin;
    private double totalBeratKg;

    public Nasabah(String kode, String nama, String noHp, String alamat) {
        setKode(kode);
        setNama(nama);
        setNoHp(noHp);
        setAlamat(alamat);
        this.tanggalDaftar = LocalDateTime.now();
    }

    // ===================== Saldo poin =====================

    public void tambahPoin(int poin, double beratKg) {
        if (poin < 0) {
            throw new IllegalArgumentException("Poin setoran tidak boleh negatif.");
        }
        saldoPoin += poin;
        totalBeratKg += beratKg;
    }

    public void kurangiPoin(int poin) {
        if (poin > saldoPoin) {
            throw new IllegalArgumentException("Saldo poin " + nama + " tidak mencukupi.");
        }
        saldoPoin -= poin;
    }

    public void resetSaldo() {
        saldoPoin = 0;
        totalBeratKg = 0;
    }

    public int getSaldoPoin() { return saldoPoin; }
    public double getTotalBeratKg() { return totalBeratKg; }

    // ===================== Getter & Setter =====================

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKode() { return kode; }
    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode nasabah tidak boleh kosong.");
        }
        this.kode = kode.trim();
    }

    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.trim().length() < 3) {
            throw new IllegalArgumentException("Nama nasabah minimal 3 huruf.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("0[0-9]{9,13}")) {
            throw new IllegalArgumentException("No. HP harus angka, diawali 0, 10-14 digit.");
        }
        this.noHp = noHp.trim();
    }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) {
        if (alamat == null || alamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat (RT/RW) wajib diisi.");
        }
        this.alamat = alamat.trim();
    }

    public LocalDateTime getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(LocalDateTime tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }

    /** Dipakai JComboBox untuk menampilkan nasabah. */
    @Override
    public String toString() {
        return kode + "  •  " + nama;
    }
}
