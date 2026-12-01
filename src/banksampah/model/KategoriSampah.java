package banksampah.model;

import banksampah.util.Format;

import java.util.HashMap;

/**
 * ABSTRACTION: kelas induk abstrak untuk semua kategori sampah.
 * Tidak bisa di-new langsung; subclass (Plastik, Kertas, Logam) wajib
 * mengisi method abstrak dan menentukan cara konversi poinnya sendiri.
 *
 * ENCAPSULATION: atribut private, diubah lewat setter yang memvalidasi.
 */
public abstract class KategoriSampah implements Konversi {

    private String jenis;
    private double beratKg;
    private boolean bersih;   // sudah bersih & terpilah?

    protected KategoriSampah(String jenis, double beratKg, boolean bersih) {
        setJenis(jenis);
        setBeratKg(beratKg);
        this.bersih = bersih;
    }

    // ===================== Method abstrak =====================

    /** "PLASTIK", "KERTAS", atau "LOGAM" (disimpan di database). */
    public abstract String getKode();

    /** Nama tampilan, mis. "Plastik". */
    public abstract String getNama();

    /** Daftar jenis sampah pada kategori ini (urut untuk combo box). */
    public abstract String[] getDaftarJenis();

    /** Tabel tarif poin per kg untuk setiap jenis (HashMap jenis -> poin/kg). */
    protected abstract HashMap<String, Integer> getTabelTarif();

    // ===================== Method konkret =====================

    /** Tarif poin/kg untuk jenis yang dipilih (diambil dari HashMap subclass). */
    public int getTarifPerKg() {
        Integer tarif = getTabelTarif().get(jenis);
        return tarif == null ? 0 : tarif;
    }

    /** Nilai rupiah dari poin hasil konversi. */
    public double getNilaiRupiah() {
        return konversiPoin() * NILAI_RUPIAH_PER_POIN;
    }

    public String getDetail() {
        return jenis + " • " + Format.kg(beratKg);
    }

    /**
     * Factory: membuat objek subclass yang tepat dari kode kategori.
     * Hasilnya bertipe induk (KategoriSampah) -> polymorphism.
     */
    public static KategoriSampah buat(String kodeKategori, String jenis, double berat, boolean bersih) {
        switch (kodeKategori) {
            case "PLASTIK": return new SampahPlastik(jenis, berat, bersih);
            case "KERTAS": return new SampahKertas(jenis, berat, bersih);
            case "LOGAM": return new SampahLogam(jenis, berat, bersih);
            default: throw new IllegalArgumentException("Kategori tidak dikenal: " + kodeKategori);
        }
    }

    /** Daftar jenis untuk kode kategori tertentu (tanpa membuat objek). */
    public static String[] daftarJenis(String kodeKategori) {
        switch (kodeKategori) {
            case "PLASTIK": return SampahPlastik.jenisTersedia();
            case "KERTAS": return SampahKertas.jenisTersedia();
            case "LOGAM": return SampahLogam.jenisTersedia();
            default: return new String[0];
        }
    }

    // ===================== Getter & Setter =====================

    public String getJenis() { return jenis; }

    public void setJenis(String jenis) {
        if (jenis == null || !getTabelTarif().containsKey(jenis)) {
            throw new IllegalArgumentException("Jenis sampah tidak valid untuk kategori ini.");
        }
        this.jenis = jenis;
    }

    public double getBeratKg() { return beratKg; }

    public void setBeratKg(double beratKg) {
        if (beratKg <= 0 || beratKg > 500) {
            throw new IllegalArgumentException("Berat timbangan harus antara 0 - 500 kg.");
        }
        this.beratKg = beratKg;
    }

    public boolean isBersih() { return bersih; }

    public void setBersih(boolean bersih) { this.bersih = bersih; }
}
