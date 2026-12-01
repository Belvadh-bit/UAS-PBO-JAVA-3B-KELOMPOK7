package banksampah.model;

/**
 * ABSTRACTION (interface): kontrak untuk sesuatu yang bisa dikonversi menjadi poin.
 * Setiap kategori sampah wajib punya cara sendiri untuk menghitung poinnya.
 */
public interface Konversi {

    /** Nilai tukar poin ke rupiah: 1 poin = Rp 1. */
    double NILAI_RUPIAH_PER_POIN = 1.0;

    /** Hitung jumlah poin yang didapat. */
    int konversiPoin();

    /** Penjelasan singkat aturan konversi (untuk ditampilkan di GUI). */
    String getAturanKonversi();
}
