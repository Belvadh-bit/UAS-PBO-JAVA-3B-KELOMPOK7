package banksampah.util;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Helper format tampilan: rupiah, poin, berat, dan tanggal. */
public final class Format {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter TANGGAL_SINGKAT = DateTimeFormatter.ofPattern("d MMM yyyy", ID);

    private Format() {
    }

    public static String angka(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(nilai);
    }

    public static String rupiah(double nilai) {
        return "Rp " + angka(nilai);
    }

    public static String poin(int nilai) {
        return angka(nilai) + " poin";
    }

    public static String kg(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(ID);
        nf.setMinimumFractionDigits(1);
        nf.setMaximumFractionDigits(2);
        return nf.format(nilai) + " kg";
    }

    public static String tanggal(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(TANGGAL);
    }

    /** Tanggal pendek untuk tabel, mis. "14 Nov 2026". */
    public static String tanggalSingkat(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(TANGGAL_SINGKAT);
    }
}
