package banksampah.model;

import java.util.HashMap;

/**
 * INHERITANCE: SampahPlastik turunan KategoriSampah.
 * Aturan: poin = berat x tarif; bonus +20% jika bersih & terpilah.
 */
public class SampahPlastik extends KategoriSampah {

    private static final String[] JENIS = {"Botol PET", "Gelas Plastik", "Kresek/Campur"};
    private static final HashMap<String, Integer> TARIF = new HashMap<>();

    static {
        TARIF.put("Botol PET", 4000);
        TARIF.put("Gelas Plastik", 3000);
        TARIF.put("Kresek/Campur", 1000);
    }

    public SampahPlastik(String jenis, double beratKg, boolean bersih) {
        super(jenis, beratKg, bersih);
    }

    /** POLYMORPHISM (override): aturan konversi khusus plastik. */
    @Override
    public int konversiPoin() {
        double poin = getBeratKg() * getTarifPerKg();
        if (isBersih()) {
            poin *= 1.2;
        }
        return (int) Math.round(poin);
    }

    @Override
    public String getAturanKonversi() {
        return "Bersih & terpilah: bonus +20% poin";
    }

    @Override public String getKode() { return "PLASTIK"; }
    @Override public String getNama() { return "Plastik"; }
    @Override public String[] getDaftarJenis() { return JENIS; }

    /** Daftar jenis tanpa perlu membuat objek (dipakai combo box GUI). */
    public static String[] jenisTersedia() { return JENIS.clone(); }
    @Override protected HashMap<String, Integer> getTabelTarif() { return TARIF; }
}
