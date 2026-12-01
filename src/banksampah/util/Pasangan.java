package banksampah.util;

/**
 * GENERIC DASAR: kelas pembungkus dua nilai dengan tipe bebas.
 * Contoh: Pasangan<Double, Integer> rekap = new Pasangan<>(12.5, 40000);
 * (total berat & total poin satu kategori). Tidak perlu casting saat mengambil nilainya.
 */
public class Pasangan<K, V> {

    private K kunci;
    private V nilai;

    public Pasangan(K kunci, V nilai) {
        this.kunci = kunci;
        this.nilai = nilai;
    }

    public K getKunci() { return kunci; }
    public void setKunci(K kunci) { this.kunci = kunci; }

    public V getNilai() { return nilai; }
    public void setNilai(V nilai) { this.nilai = nilai; }

    @Override
    public String toString() {
        return kunci + " = " + nilai;
    }
}
