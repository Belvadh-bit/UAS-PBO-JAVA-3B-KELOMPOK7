package banksampah.model;

/**
 * INHERITANCE: Setoran turunan Transaksi.
 * Satu setoran berisi satu objek KategoriSampah (Plastik / Kertas / Logam).
 */
public class Setoran extends Transaksi {

    private KategoriSampah sampah;

    public Setoran(String kode, int nasabahId, KategoriSampah sampah) {
        super(kode, nasabahId);
        setSampah(sampah);
    }

    @Override
    public String getJenisTransaksi() {
        return "Setoran";
    }

    /** POLYMORPHISM: memanggil konversiPoin() milik subclass sampah yang sebenarnya. */
    @Override
    public int getPerubahanPoin() {
        return sampah.konversiPoin();
    }

    @Override
    public String getKeterangan() {
        return sampah.getNama() + " • " + sampah.getDetail();
    }

    public KategoriSampah getSampah() { return sampah; }

    public void setSampah(KategoriSampah sampah) {
        if (sampah == null) {
            throw new IllegalArgumentException("Data sampah wajib diisi.");
        }
        this.sampah = sampah;
    }
}
