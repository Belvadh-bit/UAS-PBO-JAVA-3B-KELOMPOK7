package banksampah.model;

import java.util.HashMap;

/**
 * INHERITANCE: SampahLogam turunan KategoriSampah.
 * Aturan: kotor/berkarat dipotong 10%; setoran minimal 5 kg dapat bonus 500 poin.
 */
public class SampahLogam extends KategoriSampah {

    public static final double BERAT_BONUS = 5.0;
    public static final int POIN_BONUS = 500;

    private static final String[] JENIS = {"Aluminium", "Besi", "Tembaga"};
    private static final HashMap<String, Integer> TARIF = new HashMap<>();

    static {
        TARIF.put("Aluminium", 12000);
        TARIF.put("Besi", 4000);
        TARIF.put("Tembaga", 55000);
    }

    public SampahLogam(String jenis, double beratKg, boolean bersih) {
        super(jenis, beratKg, bersih);
    }

    /** POLYMORPHISM (override): aturan konversi khusus logam. */
    @Override
    public int konversiPoin() {
        double poin = getBeratKg() * getTarifPerKg();
        if (!isBersih()) {
            poin *= 0.9;
        }
        if (getBeratKg() >= BERAT_BONUS) {
            poin += POIN_BONUS;
        }
        return (int) Math.round(poin);
    }

    @Override
    public String getAturanKonversi() {
        return "Kotor/berkarat -10%; minimal 5 kg bonus +500 poin";
    }

    @Override public String getKode() { return "LOGAM"; }
    @Override public String getNama() { return "Logam"; }
    @Override public String[] getDaftarJenis() { return JENIS; }

    /** Daftar jenis tanpa perlu membuat objek (dipakai combo box GUI). */
    public static String[] jenisTersedia() { return JENIS.clone(); }
    @Override protected HashMap<String, Integer> getTabelTarif() { return TARIF; }
}
