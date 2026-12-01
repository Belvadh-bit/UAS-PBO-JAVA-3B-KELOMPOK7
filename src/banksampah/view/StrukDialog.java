package banksampah.view;

import banksampah.util.Struk;
import banksampah.view.MainFrame.Tema;
import banksampah.view.MainFrame.TombolModern;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Pratinjau + pencetakan struk penukaran poin.
 *  - Pratinjau digambar dengan kode yang sama dengan pencetakan, jadi hasil cetak = tampilan layar.
 *  - Cetak lewat dialog printer bawaan sistem (printer thermal 58/80 mm atau kertas A4).
 *  - Cadangan: simpan struk sebagai gambar PNG.
 */
public class StrukDialog extends JDialog {

    private static final double MM = 72.0 / 25.4;   // 1 mm = 2,83 poin cetak

    /** Pilihan ukuran kertas. lebarIsi = area tulis (pt), lebarKertas = lebar fisik gulungan (pt, 0 = A4). */
    private enum Ukuran {
        MM80("Thermal 80 mm", 204, 80 * MM),
        MM58("Thermal 58 mm", 136, 58 * MM),
        A4("Kertas A4", 204, 0);

        final String label;
        final int lebarIsi;
        final double lebarKertas;

        Ukuran(String label, int lebarIsi, double lebarKertas) {
            this.label = label;
            this.lebarIsi = lebarIsi;
            this.lebarKertas = lebarKertas;
        }

        @Override
        public String toString() { return label; }
    }

    private final Struk struk;
    private final KertasStruk kertas;
    private final JComboBox<Ukuran> cbUkuran = new JComboBox<>(Ukuran.values());
    private final TombolModern btnCetak = new TombolModern("Cetak Struk", TombolModern.Gaya.PRIMER);
    private final TombolModern btnGambar = new TombolModern("Simpan Gambar", TombolModern.Gaya.GARIS);
    private final TombolModern btnTutup = new TombolModern("Tutup", TombolModern.Gaya.GARIS);

    public StrukDialog(Frame owner, Struk struk) {
        super(owner, "Struk Penukaran " + struk.getKode(), true);
        this.struk = struk;
        this.kertas = new KertasStruk(struk, Ukuran.MM80.lebarIsi);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Tema.KARTU);
        isi.setBorder(new EmptyBorder(20, 22, 18, 22));

        // ---- kepala ----
        JPanel judul = new JPanel(new GridLayout(2, 1, 0, 3));
        judul.setOpaque(false);
        judul.add(Tema.label("Struk Penukaran  •  " + struk.getKode(), Font.BOLD, 17, Tema.TEKS));
        judul.add(Tema.label("Periksa pratinjau, lalu cetak untuk diberikan ke nasabah",
                Font.PLAIN, 12, Tema.TEKS_SAMAR));
        isi.add(judul, BorderLayout.NORTH);

        // ---- pratinjau kertas ----
        JPanel meja = new JPanel(new GridBagLayout());
        meja.setBackground(new Color(229, 231, 235));
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTH;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.insets = new Insets(18, 18, 18, 18);
        JPanel bayangan = new JPanel(new BorderLayout());
        bayangan.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219)));
        bayangan.add(kertas);
        meja.add(bayangan, gc);
        JScrollPane sp = new JScrollPane(meja);
        Tema.gayaScroll(sp);
        sp.setBorder(new Tema.BorderBulat(Tema.GARIS, 12, 1));
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setPreferredSize(new Dimension(440, 500));
        isi.add(sp, BorderLayout.CENTER);

        // ---- bawah: ukuran kertas + tombol ----
        Tema.gayaCombo(cbUkuran);
        cbUkuran.setPreferredSize(new Dimension(170, 40));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        kiri.add(Tema.label("Kertas", Font.BOLD, 12, Tema.TEKS_SAMAR));
        kiri.add(cbUkuran);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        kanan.add(btnGambar);
        kanan.add(btnTutup);
        kanan.add(btnCetak);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(kiri, BorderLayout.WEST);
        bawah.add(kanan, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);

        setContentPane(isi);
        pack();
        setMinimumSize(new Dimension(getWidth(), 520));
        setLocationRelativeTo(owner);

        // ---- event ----
        cbUkuran.addActionListener(e -> kertas.setLebar(((Ukuran) cbUkuran.getSelectedItem()).lebarIsi));
        btnCetak.addActionListener(e -> cetak());
        btnGambar.addActionListener(e -> simpanGambar());
        btnTutup.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnCetak);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // =========================================================
    //                        CETAK
    // =========================================================

    private void cetak() {
        if (PrinterJob.lookupPrintServices().length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada printer yang terdeteksi di komputer ini.\n\n"
                    + "• Pasang / hidupkan printer, atau\n"
                    + "• pilih printer virtual (mis. \"Microsoft Print to PDF\"), atau\n"
                    + "• klik \"Simpan Gambar\" untuk menyimpan struk sebagai PNG.",
                    "Printer Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Ukuran u = (Ukuran) cbUkuran.getSelectedItem();
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Struk " + struk.getKode());

        PageFormat pf = job.defaultPage();
        if (u.lebarKertas > 0) {
            // gulungan thermal: tinggi kertas mengikuti panjang struk
            double tinggi = kertas.getTinggiPt() + 20;
            Paper p = new Paper();
            p.setSize(u.lebarKertas, tinggi);
            p.setImageableArea((u.lebarKertas - u.lebarIsi) / 2, 0, u.lebarIsi, tinggi);
            pf.setPaper(p);
            pf = job.validatePage(pf);
        }
        job.setPrintable(kertas, pf);
        if (!job.printDialog()) return;   // dibatalkan di dialog printer

        btnCetak.setEnabled(false);
        cbUkuran.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws PrinterException {
                job.print();
                return null;
            }

            @Override
            protected void done() {
                btnCetak.setEnabled(true);
                cbUkuran.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(StrukDialog.this, "Struk " + struk.getKode()
                            + " dikirim ke printer.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    Throwable sebab = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(StrukDialog.this,
                            "Struk gagal dicetak:\n" + sebab.getMessage(), "Gagal Cetak", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void simpanGambar() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan struk sebagai gambar");
        fc.setSelectedFile(new File("Struk-" + struk.getKode() + ".png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png")) f = new File(f.getParentFile(), f.getName() + ".png");
        try {
            ImageIO.write(kertas.keGambar(3), "png", f);
            JOptionPane.showMessageDialog(this, "Struk disimpan di:\n" + f.getAbsolutePath(),
                    "Tersimpan", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan gambar:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    //        KERTAS STRUK: digambar sekali, dipakai layar & printer
    // =========================================================

    static class KertasStruk extends JComponent implements Printable {

        private static final double SKALA = 1.6;                 // zoom pratinjau di layar
        private static final double M = 10;                      // margin kiri-kanan (pt)
        private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

        private final Struk struk;
        private int lebar;
        private int tinggi;
        private Font fNormal, fTebal, fJudul, fTotal, fKecil;

        KertasStruk(Struk struk, int lebar) {
            this.struk = struk;
            setOpaque(true);
            setLebar(lebar);
        }

        int getTinggiPt() { return tinggi; }

        void setLebar(int lebar) {
            this.lebar = lebar;
            double fs = lebar < 180 ? 0.88 : 1.0;   // kertas sempit: huruf sedikit lebih kecil
            fNormal = mono(Font.PLAIN, 8.5 * fs);
            fTebal = mono(Font.BOLD, 8.5 * fs);
            fJudul = mono(Font.BOLD, 14 * fs);
            fTotal = mono(Font.BOLD, 11.5 * fs);
            fKecil = mono(Font.PLAIN, 7 * fs);

            BufferedImage ukur = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = ukur.createGraphics();
            tinggi = (int) Math.ceil(gambar(g, false));
            g.dispose();

            setPreferredSize(new Dimension((int) Math.ceil(lebar * SKALA), (int) Math.ceil(tinggi * SKALA)));
            revalidate();
            repaint();
        }

        private static Font mono(int gaya, double ukuran) {
            return new Font(Font.MONOSPACED, gaya, 10).deriveFont((float) ukuran);
        }

        // ---------------- pengukuran teks ----------------

        private static double lebarTeks(Font f, String s) { return f.getStringBounds(s, FRC).getWidth(); }
        private static double tinggiBaris(Font f) { return f.getLineMetrics("Ag", FRC).getHeight() * 1.12; }
        private static double naik(Font f) { return f.getLineMetrics("Ag", FRC).getAscent(); }

        private static ArrayList<String> bungkus(String teks, Font f, double maks) {
            ArrayList<String> hasil = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String kata : (teks == null ? "" : teks).trim().split("\\s+")) {
                if (kata.isEmpty()) continue;
                while (lebarTeks(f, kata) > maks && kata.length() > 1) {   // kata terlalu panjang: potong
                    int n = kata.length();
                    while (n > 1 && lebarTeks(f, kata.substring(0, n)) > maks) n--;
                    if (cur.length() > 0) { hasil.add(cur.toString()); cur.setLength(0); }
                    hasil.add(kata.substring(0, n));
                    kata = kata.substring(n);
                }
                if (cur.length() == 0) {
                    cur.append(kata);
                } else if (lebarTeks(f, cur + " " + kata) <= maks) {
                    cur.append(' ').append(kata);
                } else {
                    hasil.add(cur.toString());
                    cur.setLength(0);
                    cur.append(kata);
                }
            }
            if (cur.length() > 0) hasil.add(cur.toString());
            if (hasil.isEmpty()) hasil.add("");
            return hasil;
        }

        // ---------------- menggambar ----------------

        /** Gambar seluruh struk mulai (0,0). @return tinggi total dalam pt; tampil=false hanya mengukur. */
        private double gambar(Graphics2D g, boolean tampil) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setColor(Color.BLACK);

            double maks = lebar - 2 * M;
            double y = 14;
            for (Struk.Baris b : struk.getBaris()) {
                switch (b.tipe) {
                    case JUDUL:        y = tengah(g, tampil, b.kiri, fJudul, y, maks) + 3; break;
                    case TENGAH:       y = tengah(g, tampil, b.kiri, fNormal, y, maks); break;
                    case TENGAH_TEBAL: y = tengah(g, tampil, b.kiri, fTebal, y, maks); break;
                    case KECIL:        y = tengah(g, tampil, b.kiri, fKecil, y, maks); break;
                    case PEMISAH:
                        if (tampil) {
                            g.setStroke(new BasicStroke(0.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                                    10f, new float[]{3f, 2f}, 0f));
                            g.draw(new Line2D.Double(M, y + 4, lebar - M, y + 4));
                        }
                        y += 9;
                        break;
                    case GANDA:
                        if (tampil) {
                            g.setStroke(new BasicStroke(0.7f));
                            g.draw(new Line2D.Double(M, y + 3, lebar - M, y + 3));
                            g.draw(new Line2D.Double(M, y + 5.5, lebar - M, y + 5.5));
                        }
                        y += 9;
                        break;
                    case KIRI_KANAN:   y = kiriKanan(g, tampil, b.kiri, b.kanan, fNormal, fTebal, y, maks); break;
                    case TOTAL:        y = kiriKanan(g, tampil, b.kiri, b.kanan, fTotal, fTotal, y, maks) + 1; break;
                    case WRAP:
                        for (String s : bungkus(b.kiri, fNormal, maks)) {
                            if (tampil) { g.setFont(fNormal); g.drawString(s, (float) M, (float) (y + naik(fNormal))); }
                            y += tinggiBaris(fNormal);
                        }
                        break;
                    case JARAK:        y += 12; break;
                    case TTD:          y = tandaTangan(g, tampil, b.kiri, b.kanan, y, maks); break;
                    default: break;
                }
            }
            return y + 8;
        }

        private double tengah(Graphics2D g, boolean tampil, String teks, Font f, double y, double maks) {
            for (String s : bungkus(teks, f, maks)) {
                if (tampil) {
                    g.setFont(f);
                    g.drawString(s, (float) (M + (maks - lebarTeks(f, s)) / 2), (float) (y + naik(f)));
                }
                y += tinggiBaris(f);
            }
            return y;
        }

        private double kiriKanan(Graphics2D g, boolean tampil, String kiri, String kanan,
                                 Font fKiri, Font fKanan, double y, double maks) {
            kanan = kanan == null ? "" : kanan;
            double lh = Math.max(tinggiBaris(fKiri), tinggiBaris(fKanan));
            double wl = lebarTeks(fKiri, kiri), wr = lebarTeks(fKanan, kanan);
            if (wl + wr + 8 <= maks) {                       // muat satu baris
                if (tampil) {
                    g.setFont(fKiri);
                    g.drawString(kiri, (float) M, (float) (y + naik(fKiri)));
                    g.setFont(fKanan);
                    g.drawString(kanan, (float) (M + maks - wr), (float) (y + naik(fKanan)));
                }
                return y + lh;
            }
            if (tampil) {                                    // tidak muat: label dulu, nilai di bawahnya rata kanan
                g.setFont(fKiri);
                g.drawString(kiri, (float) M, (float) (y + naik(fKiri)));
            }
            y += lh;
            for (String s : bungkus(kanan, fKanan, maks - 16)) {
                if (tampil) {
                    g.setFont(fKanan);
                    g.drawString(s, (float) (M + maks - lebarTeks(fKanan, s)), (float) (y + naik(fKanan)));
                }
                y += lh;
            }
            return y;
        }

        private double tandaTangan(Graphics2D g, boolean tampil, String kiri, String kanan, double y, double maks) {
            double kolom = maks / 2;
            if (tampil) {
                g.setFont(fNormal);
                g.drawString(kiri, (float) (M + (kolom - lebarTeks(fNormal, kiri)) / 2), (float) (y + naik(fNormal)));
                g.drawString(kanan, (float) (M + kolom + (kolom - lebarTeks(fNormal, kanan)) / 2),
                        (float) (y + naik(fNormal)));
            }
            y += tinggiBaris(fNormal) + 32;                  // ruang tanda tangan
            if (tampil) {
                g.setStroke(new BasicStroke(0.7f));
                g.draw(new Line2D.Double(M + 6, y, M + kolom - 6, y));
                g.draw(new Line2D.Double(M + kolom + 6, y, M + maks - 6, y));
            }
            return y + 4;
        }

        // ---------------- layar, printer, file ----------------

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.scale(SKALA, SKALA);
            gambar(g, true);
            g.dispose();
        }

        @Override
        public int print(Graphics g, PageFormat pf, int halaman) {
            if (halaman > 0) return NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) g.create();
            double x = pf.getImageableX();
            double y = pf.getImageableY();
            double skala = Math.min(1.0, pf.getImageableWidth() / lebar);   // jaga-jaga area cetak lebih sempit
            if (pf.getImageableWidth() > lebar * 1.5) {                      // kertas lebar (A4): taruh di tengah atas
                x += (pf.getImageableWidth() - lebar) / 2;
                y += 24;
            }
            g2.translate(x, y);
            g2.scale(skala, skala);
            gambar(g2, true);
            g2.dispose();
            return PAGE_EXISTS;
        }

        BufferedImage keGambar(int faktor) {
            BufferedImage img = new BufferedImage(lebar * faktor, tinggi * faktor, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, img.getWidth(), img.getHeight());
            g.scale(faktor, faktor);
            gambar(g, true);
            g.dispose();
            return img;
        }
    }
}
