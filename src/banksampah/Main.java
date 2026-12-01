package banksampah;

import banksampah.db.Koneksi;
import banksampah.view.LoginFrame;
import banksampah.view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.Connection;
import java.util.Locale;

/** Titik masuk aplikasi BankSampahKu: cek koneksi DB -> halaman login admin -> dashboard. */
public class Main {

    public static void main(String[] args) {
        // aktifkan anti-aliasing teks & pasang tema modern
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        Locale.setDefault(Locale.forLanguageTag("id-ID"));   // angka format Indonesia (1.000,5)
        MainFrame.Tema.pasang();

        SwingUtilities.invokeLater(() -> {
            try (Connection c = Koneksi.getConnection()) {
                LoginFrame.tampil();   // admin harus login dulu sebelum masuk dashboard
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Tidak bisa terhubung ke database.\n\n" + e.getMessage()
                        + "\n\nPastikan:\n"
                        + "1. MySQL (XAMPP) sudah berjalan\n"
                        + "2. File database/bank_sampah_db.sql sudah di-import\n"
                        + "3. mysql-connector-j sudah ada di folder lib\n"
                        + "4. User/password di banksampah/db/Koneksi.java sudah benar",
                        "Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
