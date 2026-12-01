package banksampah.util;

import banksampah.model.Penarikan;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Isi struk penukaran poin dalam bentuk daftar baris.
 * Kelas ini murni data (tanpa GUI) sehingga dipakai bersama oleh pratinjau layar dan pencetakan.
 */
public final class Struk {

    public enum Tipe { JUDUL, TENGAH, TENGAH_TEBAL, KECIL, PEMISAH, GANDA, KIRI_KANAN, TOTAL, WRAP, JARAK, TTD }

    public static final class Baris {
        public final Tipe tipe;
        public final String kiri;
        public final String kanan;

        Baris(Tipe tipe, String kiri, String kanan) {
            this.tipe = tipe;
            this.kiri = kiri;
            this.kanan = kanan;
        }
    }

    private final String kode;
    private final ArrayList<Baris> baris = new ArrayList<>();

    private Struk(String kode) {
        this.kode = kode;
    }

    public String getKode() { return kode; }
    public ArrayList<Baris> getBaris() { return baris; }

    private Struk tambah(Tipe t, String kiri, String kanan) {
        baris.add(new Baris(t, kiri, kanan));
        return this;
    }

    /**
     * Susun struk untuk satu penukaran poin.
     * @param saldoSetelah saldo poin nasabah sesudah penukaran ini
     * @param petugas      nama admin yang memproses
     */
    public static Struk penukaran(Penarikan p, int saldoSetelah, String petugas) {
        Struk s = new Struk(p.getKode());
        NumberFormat kurs = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        kurs.setMaximumFractionDigits(2);

        s.tambah(Tipe.JUDUL, "BANKSAMPAHKU", null)
         .tambah(Tipe.TENGAH, "Bank Sampah Digital & Daur Ulang", null)
         .tambah(Tipe.PEMISAH, null, null)
         .tambah(Tipe.TENGAH_TEBAL, "STRUK PENUKARAN POIN", null)
         .tambah(Tipe.PEMISAH, null, null)
         .tambah(Tipe.KIRI_KANAN, "No. Struk", p.getKode())
         .tambah(Tipe.KIRI_KANAN, "Tanggal", Format.tanggal(p.getTanggal()))
         .tambah(Tipe.KIRI_KANAN, "Petugas", petugas)
         .tambah(Tipe.PEMISAH, null, null)
         .tambah(Tipe.KIRI_KANAN, "Nasabah", p.getNamaNasabah())
         .tambah(Tipe.KIRI_KANAN, "ID Nasabah", p.getKodeNasabah())
         .tambah(Tipe.PEMISAH, null, null)
         .tambah(Tipe.KIRI_KANAN, "Penukaran", p.getJenis().getLabel())
         .tambah(Tipe.KIRI_KANAN, "Poin Ditukar", Format.angka(p.getJumlahPoin()))
         .tambah(Tipe.KIRI_KANAN, "Kurs", "1 poin = Rp " + kurs.format(p.getJenis().getKurs()));

        double bonus = p.getNilaiRupiah() - p.getJumlahPoin();
        if (bonus > 0.5) {
            long persen = Math.round((p.getJenis().getKurs() - 1) * 100);
            s.tambah(Tipe.KIRI_KANAN, "Bonus " + persen + "%", "+ " + Format.rupiah(bonus));
        }

        s.tambah(Tipe.GANDA, null, null)
         .tambah(Tipe.TOTAL, "DITERIMA", Format.rupiah(p.getNilaiRupiah()))
         .tambah(Tipe.GANDA, null, null)
         .tambah(Tipe.KIRI_KANAN, "Saldo Sebelum", Format.poin(saldoSetelah + p.getJumlahPoin()))
         .tambah(Tipe.KIRI_KANAN, "Saldo Sesudah", Format.poin(saldoSetelah));

        if (p.getCatatan() != null) {
            s.tambah(Tipe.PEMISAH, null, null)
             .tambah(Tipe.WRAP, "Catatan: " + p.getCatatan(), null);
        }

        s.tambah(Tipe.PEMISAH, null, null)
         .tambah(Tipe.TENGAH, "Terima kasih sudah memilah sampah!", null)
         .tambah(Tipe.KECIL, "Simpan struk ini sebagai bukti penukaran.", null)
         .tambah(Tipe.JARAK, null, null)
         .tambah(Tipe.TTD, "Nasabah", "Petugas")
         .tambah(Tipe.JARAK, null, null);
        return s;
    }
}
