package banksampah.model;

import java.util.HashMap;

/**
 * INHERITANCE: SampahKertas turunan KategoriSampah.
 * Aturan: berat dihitung per kelipatan 0,5 kg (dibulatkan ke bawah);
 * kertas basah / tercampur dipotong 30%.
 */
public class SampahKertas extends KategoriSampah {

    private static final String[] JENIS = {"Kardus", "HVS/Arsip", "Koran/Majalah"};
    private static final HashMap<String, Integer> TARIF = new HashMap<>();

    static {
        TARIF.put("Kardus", 2500);
        TARIF.put("HVS/Arsip", 3000);
        TARIF.put("Koran/Majalah", 2000);
    }

    public SampahKertas(String jenis, double beratKg, boolean bersih) {
        super(jenis, beratKg, bersih);
    }

    /** Berat yang dihitung: kelipatan 0,5 kg ke bawah (mis. 6,3 kg -> 6,0 kg). */
    public double getBeratDihitung() {
        return Math.floor(getBeratKg() * 2) / 2.0;
    }

    /** POLYMORPHISM (override): aturan konversi khusus kertas. */
    @Override
    public int konversiPoin() {
        double poin = getBeratDihitung() * getTarifPerKg();
        if (!isBersih()) {
            poin *= 0.7;
        }
        return (int) Math.round(poin);
    }

    @Override
    public String getAturanKonversi() {
        return "Dihitung per 0,5 kg; basah/tercampur dipotong 30%";
    }

    @Override public String getKode() { return "KERTAS"; }
    @Override public String getNama() { return "Kertas"; }
    @Override public String[] getDaftarJenis() { return JENIS; }

    /** Daftar jenis tanpa perlu membuat objek (dipakai combo box GUI). */
    public static String[] jenisTersedia() { return JENIS.clone(); }
    @Override protected HashMap<String, Integer> getTabelTarif() { return TARIF; }
}
