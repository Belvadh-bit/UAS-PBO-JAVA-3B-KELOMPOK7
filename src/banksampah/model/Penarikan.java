package banksampah.model;

/**
 * INHERITANCE: Penarikan (penukaran poin) turunan Transaksi.
 */
public class Penarikan extends Transaksi {

    /** Pilihan penukaran poin beserta minimal poin dan nilai tukarnya. */
    public enum JenisPenukaran {
        TUNAI("Tunai", 10000, 1.00),
        SEMBAKO("Sembako", 25000, 1.05),   // bonus 5% dalam bentuk sembako
        PULSA("Pulsa", 5000, 1.00);

        private final String label;
        private final int minimalPoin;
        private final double kurs;

        JenisPenukaran(String label, int minimalPoin, double kurs) {
            this.label = label;
            this.minimalPoin = minimalPoin;
            this.kurs = kurs;
        }

        public String getLabel() { return label; }
        public int getMinimalPoin() { return minimalPoin; }
        public double getKurs() { return kurs; }

        @Override
        public String toString() { return label; }
    }

    private JenisPenukaran jenis;
    private int jumlahPoin;

    public Penarikan(String kode, int nasabahId, JenisPenukaran jenis, int jumlahPoin) {
        super(kode, nasabahId);
        setJenis(jenis);
        setJumlahPoin(jumlahPoin);
    }

    /** Nilai yang diterima nasabah dalam rupiah. */
    public double getNilaiRupiah() {
        return jumlahPoin * Konversi.NILAI_RUPIAH_PER_POIN * jenis.getKurs();
    }

    @Override
    public String getJenisTransaksi() {
        return "Penukaran";
    }

    /** POLYMORPHISM: penarikan mengurangi saldo, jadi nilainya negatif. */
    @Override
    public int getPerubahanPoin() {
        return -jumlahPoin;
    }

    @Override
    public String getKeterangan() {
        return "Tukar " + jenis.getLabel();
    }

    public JenisPenukaran getJenis() { return jenis; }

    public void setJenis(JenisPenukaran jenis) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis penukaran wajib dipilih.");
        }
        this.jenis = jenis;
        if (jumlahPoin > 0) {
            setJumlahPoin(jumlahPoin); // cek ulang minimal poin
        }
    }

    public int getJumlahPoin() { return jumlahPoin; }

    public void setJumlahPoin(int jumlahPoin) {
        if (jumlahPoin < jenis.getMinimalPoin()) {
            throw new IllegalArgumentException("Penukaran " + jenis.getLabel() + " minimal "
                    + String.format("%,d", jenis.getMinimalPoin()).replace(',', '.') + " poin.");
        }
        this.jumlahPoin = jumlahPoin;
    }
}
