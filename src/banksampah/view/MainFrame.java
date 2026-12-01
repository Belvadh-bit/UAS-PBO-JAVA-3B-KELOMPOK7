package banksampah.view;

import banksampah.model.Admin;
import banksampah.model.KategoriSampah;
import banksampah.model.Konversi;
import banksampah.model.Nasabah;
import banksampah.model.Penarikan;
import banksampah.model.Setoran;
import banksampah.model.Transaksi;
import banksampah.service.BankSampahService;
import banksampah.util.Format;
import banksampah.util.Pasangan;
import banksampah.util.Struk;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Arc2D;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Locale;

/**
 * Jendela utama BankSampahKu (seluruh tampilan ada di file ini).
 *  - Sidebar menu   : Dashboard, Setor Sampah, Nasabah, Tukar Poin
 *  - Dashboard      : kartu statistik, rekap per kategori, aktivitas terbaru
 *  - Setor Sampah   : CRUD pencatatan penimbangan + konversi poin
 *  - Nasabah        : CRUD data warga + saldo poin + mutasi
 *  - Tukar Poin     : CRUD penarikan / penukaran poin + cetak struk
 *  - Topbar         : nama admin yang login + tombol Keluar
 */
public class MainFrame extends JFrame {

    private final BankSampahService sv = new BankSampahService();
    private final Admin admin;                 // admin yang sedang login
    private boolean sedangMuat = false;   // cegah event berantai saat combo diisi ulang

    // ---- kerangka ----
    private final CardLayout kartuHalaman = new CardLayout();
    private final JPanel panelHalaman = new JPanel(kartuHalaman);
    private final JLabel lblJudulHalaman = Tema.label("", Font.BOLD, 20, Tema.TEKS);
    private final JLabel lblSubHalaman = Tema.label("", Font.PLAIN, 13, Tema.TEKS_SAMAR);
    private final ArrayList<TombolMenu> daftarMenu = new ArrayList<>();

    // ---- dashboard ----
    private final KartuStatistik kartuNasabah =
            new KartuStatistik("Nasabah Terdaftar", KartuStatistik.Ikon.NASABAH, Tema.PRIMER);
    private final KartuStatistik kartuSampah =
            new KartuStatistik("Sampah Terkumpul", KartuStatistik.Ikon.SAMPAH, Tema.INFO);
    private final KartuStatistik kartuSaldo =
            new KartuStatistik("Saldo Poin Nasabah", KartuStatistik.Ikon.POIN, Tema.PERINGATAN);
    private final KartuStatistik kartuDitukar =
            new KartuStatistik("Poin Sudah Ditukar", KartuStatistik.Ikon.TUKAR, Tema.UNGU);
    private final JPanel panelRekap = new JPanel(new GridLayout(3, 1, 0, 14));
    private final JPanel panelAktivitas = new JPanel();
    private final JLabel lblNasabahAktif = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);

    // ---- setor sampah ----
    private ArrayList<Setoran> dataSetoran = new ArrayList<>();
    private Setoran setoranTerpilih;
    private String kategoriDipilih = "PLASTIK";
    private final JLabel lblJudulSetor = Tema.label("", Font.BOLD, 17, Tema.TEKS);
    private final JLabel lblSubSetor = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);
    private final JComboBox<Nasabah> cbNasabahSetor = new JComboBox<>();
    private final TombolSegmen segPlastik = new TombolSegmen("Plastik");
    private final TombolSegmen segKertas = new TombolSegmen("Kertas");
    private final TombolSegmen segLogam = new TombolSegmen("Logam");
    private final JComboBox<String> cbJenis = new JComboBox<>();
    private final JSpinner spBerat = new JSpinner(new SpinnerNumberModel(1.0, 0.1, 500.0, 0.1));
    private final JLabel lblTarif = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);
    private final Sakelar swBersih = new Sakelar();
    private final JLabel lblAturan = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);
    private final FieldTeks txtCatatanSetor = new FieldTeks("Contoh: kaleng minuman", false);
    private final JLabel lblPoinSetor = Tema.label("0", Font.BOLD, 26, Tema.PRIMER);
    private final JLabel lblRupiahSetor = Tema.label("", Font.BOLD, 12, Tema.TEKS);
    private final Badge badgeKategori = new Badge();
    private final JPanel aksiSetor = new JPanel();
    private final TombolModern btnSetorBaru = new TombolModern("+  Simpan Setoran", TombolModern.Gaya.PRIMER);
    private final TombolModern btnSetorSimpan = new TombolModern("Simpan", TombolModern.Gaya.PRIMER);
    private final TombolModern btnSetorHapus = new TombolModern("Hapus", TombolModern.Gaya.BAHAYA);
    private final TombolModern btnSetorBatal = new TombolModern("Batal", TombolModern.Gaya.GARIS);
    private final FieldTeks txtCariSetor = new FieldTeks("Cari kode / nasabah...", true);
    private final JComboBox<String> cbFilterKategori =
            new JComboBox<>(new String[]{"Semua Kategori", "Plastik", "Kertas", "Logam"});
    private final JLabel lblJumlahSetor = Tema.label("", Font.PLAIN, 13, Tema.TEKS_SAMAR);
    private final DefaultTableModel modelSetor = modelTabel("Kode", "Nasabah", "Kategori", "Sampah", "Poin", "Tanggal");
    private final JTable tabelSetor = new JTable(modelSetor);

    // ---- nasabah ----
    private ArrayList<Nasabah> dataNasabah = new ArrayList<>();
    private Nasabah nasabahTerpilih;
    private final JLabel lblJudulNasabah = Tema.label("", Font.BOLD, 17, Tema.TEKS);
    private final JLabel lblSubNasabah = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);
    private final FieldTeks txtNama = new FieldTeks("Contoh: Budi Santoso", false);
    private final FieldTeks txtHp = new FieldTeks("08xxxxxxxxxx", false);
    private final FieldTeks txtAlamat = new FieldTeks("Contoh: RT 01 / RW 03, Telukjambe", false);
    private final JLabel lblSaldoNasabah = Tema.label("0", Font.BOLD, 26, Tema.PRIMER);
    private final JLabel lblInfoNasabah = Tema.label("", Font.BOLD, 12, Tema.TEKS);
    private final JPanel aksiNasabah = new JPanel();
    private final TombolModern btnNasabahBaru = new TombolModern("+  Daftarkan Nasabah", TombolModern.Gaya.PRIMER);
    private final TombolModern btnNasabahSimpan = new TombolModern("Simpan", TombolModern.Gaya.PRIMER);
    private final TombolModern btnNasabahMutasi = new TombolModern("Mutasi", TombolModern.Gaya.GARIS);
    private final TombolModern btnNasabahHapus = new TombolModern("Hapus", TombolModern.Gaya.BAHAYA);
    private final TombolModern btnNasabahBatal = new TombolModern("Batal", TombolModern.Gaya.GARIS);
    private final FieldTeks txtCariNasabah = new FieldTeks("Cari kode, nama, HP, alamat...", true);
    private final JLabel lblJumlahNasabah = Tema.label("", Font.PLAIN, 13, Tema.TEKS_SAMAR);
    private final DefaultTableModel modelNasabah =
            modelTabel("Kode", "Nasabah", "Alamat", "Total Berat", "Saldo Poin", "Terdaftar");
    private final JTable tabelNasabah = new JTable(modelNasabah);

    // ---- tukar poin ----
    private ArrayList<Penarikan> dataTukar = new ArrayList<>();
    private Penarikan tukarTerpilih;
    private final JLabel lblJudulTukar = Tema.label("", Font.BOLD, 17, Tema.TEKS);
    private final JLabel lblSubTukar = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);
    private final JComboBox<Nasabah> cbNasabahTukar = new JComboBox<>();
    private final JLabel lblSaldoTersedia = Tema.label("0", Font.BOLD, 22, Tema.TEKS);
    private final TombolSegmen segTunai = new TombolSegmen("Tunai");
    private final TombolSegmen segSembako = new TombolSegmen("Sembako");
    private final TombolSegmen segPulsa = new TombolSegmen("Pulsa");
    private final JLabel lblInfoJenis = Tema.label("", Font.PLAIN, 12, Tema.TEKS_SAMAR);
    private final JSpinner spPoin = new JSpinner(new SpinnerNumberModel(10000, 0, 100000000, 1000));
    private final TombolModern btnSemuaSaldo = new TombolModern("Semua", TombolModern.Gaya.GARIS);
    private final FieldTeks txtCatatanTukar = new FieldTeks("Contoh: paket beras 5 kg", false);
    private final JLabel lblNilaiTukar = Tema.label("Rp 0", Font.BOLD, 26, Tema.PRIMER);
    private final JLabel lblSisaSaldo = Tema.label("", Font.BOLD, 12, Tema.TEKS);
    private final JPanel aksiTukar = new JPanel();
    private final TombolModern btnTukarBaru = new TombolModern("Proses Penukaran", TombolModern.Gaya.PRIMER);
    private final TombolModern btnTukarSimpan = new TombolModern("Simpan", TombolModern.Gaya.PRIMER);
    private final TombolModern btnTukarStruk = new TombolModern("Cetak Struk", TombolModern.Gaya.GARIS);
    private final TombolModern btnTukarHapus = new TombolModern("Hapus", TombolModern.Gaya.BAHAYA);
    private final TombolModern btnTukarBatal = new TombolModern("Batal", TombolModern.Gaya.GARIS);
    private final FieldTeks txtCariTukar = new FieldTeks("Cari kode atau nasabah...", true);
    private final JComboBox<Object> cbFilterJenisTukar = new JComboBox<>();
    private final JLabel lblJumlahTukar = Tema.label("", Font.PLAIN, 13, Tema.TEKS_SAMAR);
    private final DefaultTableModel modelTukar =
            modelTabel("Kode", "Nasabah", "Penukaran", "Poin", "Nilai", "Tanggal");
    private final JTable tabelTukar = new JTable(modelTukar);

    public MainFrame(Admin admin) {
        super("BankSampahKu - Sistem Bank Sampah Digital & Daur Ulang");
        this.admin = admin;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1366, 768);
        setMinimumSize(new Dimension(1200, 700));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Tema.LATAR);
        root.add(buatSidebar(), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(buatTopBar(), BorderLayout.NORTH);
        panelHalaman.setOpaque(false);
        panelHalaman.setBorder(new EmptyBorder(18, 22, 18, 22));
        panelHalaman.add(buatHalamanDashboard(), "DASHBOARD");
        panelHalaman.add(buatHalamanSetor(), "SETOR");
        panelHalaman.add(buatHalamanNasabah(), "NASABAH");
        panelHalaman.add(buatHalamanTukar(), "TUKAR");
        kanan.add(panelHalaman, BorderLayout.CENTER);
        root.add(kanan, BorderLayout.CENTER);
        setContentPane(root);

        pasangEvent();
        bersihkanSetor();
        bersihkanNasabah();
        bersihkanTukar();
        muatSemua();
        bukaHalaman(0);
    }

    // =========================================================
    //                  SIDEBAR & NAVIGASI
    // =========================================================

    private JPanel buatSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Tema.SIDEBAR);
        side.setPreferredSize(new Dimension(236, 0));
        side.setBorder(new EmptyBorder(22, 16, 20, 16));

        // logo
        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(52, 211, 153), 42, 42, new Color(16, 185, 129)));
                g2.fillRoundRect(0, 0, 42, 42, 12, 12);
                g2.setColor(Tema.SIDEBAR);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // daun
                g2.draw(new java.awt.geom.QuadCurve2D.Double(11, 31, 12, 11, 31, 11));
                g2.draw(new java.awt.geom.QuadCurve2D.Double(11, 31, 31, 31, 31, 11));
                g2.drawLine(11, 31, 24, 18);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(42, 42));
        JPanel teksLogo = new JPanel(new GridLayout(2, 1));
        teksLogo.setOpaque(false);
        teksLogo.add(Tema.label("BankSampahKu", Font.BOLD, 17, Color.WHITE));
        teksLogo.add(Tema.label("Bank Sampah Digital", Font.PLAIN, 12, Tema.SIDEBAR_TERANG));
        JPanel atas = new JPanel(new BorderLayout(12, 0));
        atas.setOpaque(false);
        atas.add(logo, BorderLayout.WEST);
        atas.add(teksLogo, BorderLayout.CENTER);

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 6));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(30, 0, 0, 0));
        JLabel judulMenu = Tema.label("MENU UTAMA", Font.BOLD, 11, new Color(110, 190, 160));
        judulMenu.setBorder(new EmptyBorder(0, 6, 4, 0));
        menu.add(judulMenu);
        String[][] item = {
            {"Dashboard", "Ringkasan bank sampah hari ini"},
            {"Setor Sampah", "Pencatatan penimbangan & konversi poin"},
            {"Nasabah", "Data warga & saldo poin"},
            {"Tukar Poin", "Penarikan / penukaran poin nasabah"}
        };
        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < item.length; i++) {
            TombolMenu tm = new TombolMenu(item[i][0], TombolMenu.Ikon.values()[i]);
            final int idx = i;
            tm.addActionListener(e -> bukaHalaman(idx));
            grup.add(tm);
            daftarMenu.add(tm);
            menu.add(tm);
        }

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.add(menu, BorderLayout.NORTH);

        // kartu info di bawah sidebar
        PanelBulat info = new PanelBulat(14, new Color(6, 95, 70));
        info.setLayout(new GridLayout(3, 1, 0, 2));
        info.setBorder(new EmptyBorder(12, 14, 12, 14));
        info.add(Tema.label("Nilai tukar", Font.PLAIN, 12, Tema.SIDEBAR_TERANG));
        info.add(Tema.label("1 poin = Rp 1", Font.BOLD, 15, Color.WHITE));
        info.add(Tema.label("Pilah sampah, tambah poin!", Font.PLAIN, 11, Tema.SIDEBAR_TERANG));

        side.add(atas, BorderLayout.NORTH);
        side.add(tengah, BorderLayout.CENTER);
        side.add(info, BorderLayout.SOUTH);
        return side;
    }

    private JPanel buatTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Tema.KARTU);
        bar.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.GARIS), new EmptyBorder(14, 24, 14, 24)));
        JPanel judul = new JPanel(new GridLayout(2, 1, 0, 2));
        judul.setOpaque(false);
        judul.add(lblJudulHalaman);
        judul.add(lblSubHalaman);
        bar.add(judul, BorderLayout.WEST);

        String hariIni = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")));
        PanelBulat tgl = new PanelBulat(20, Tema.LATAR);
        tgl.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        tgl.setBorder(new EmptyBorder(8, 16, 8, 16));
        tgl.add(Tema.label(hariIni, Font.BOLD, 13, Tema.TEKS_SAMAR));
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kanan.setOpaque(false);
        kanan.add(tgl);
        kanan.add(buatChipAdmin());
        bar.add(kanan, BorderLayout.EAST);
        return bar;
    }

    /** Avatar + nama admin yang login, dan tombol Keluar. */
    private JPanel buatChipAdmin() {
        JComponent avatar = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(52, 211, 153), 36, 36, Tema.PRIMER));
                g2.fillOval(0, 0, 35, 35);
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.font(Font.BOLD, 15));
                FontMetrics fm = g2.getFontMetrics();
                String huruf = admin.getInisial();
                g2.drawString(huruf, (36 - fm.stringWidth(huruf)) / 2, (36 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));

        JPanel nama = new JPanel(new GridLayout(2, 1, 0, 0));
        nama.setOpaque(false);
        nama.add(Tema.label(admin.getNamaLengkap(), Font.BOLD, 13, Tema.TEKS));
        nama.add(Tema.label("Admin  •  @" + admin.getUsername(), Font.PLAIN, 11, Tema.TEKS_SAMAR));

        TombolModern keluar = new TombolModern("Keluar", TombolModern.Gaya.GARIS);
        keluar.setBorder(new EmptyBorder(8, 16, 8, 16));
        keluar.addActionListener(e -> keluar());

        JPanel chip = new JPanel(new BorderLayout(10, 0));
        chip.setOpaque(false);
        chip.add(avatar, BorderLayout.WEST);
        chip.add(nama, BorderLayout.CENTER);
        JPanel semua = new JPanel(new BorderLayout(14, 0));
        semua.setOpaque(false);
        semua.add(chip, BorderLayout.CENTER);
        semua.add(keluar, BorderLayout.EAST);
        return semua;
    }

    private void keluar() {
        if (!konfirmasi("Keluar dari akun " + admin.getNamaLengkap() + "?")) return;
        dispose();
        LoginFrame.tampil();
    }

    private void bukaHalaman(int idx) {
        String[] kunci = {"DASHBOARD", "SETOR", "NASABAH", "TUKAR"};
        String[][] teks = {
            {"Dashboard", "Ringkasan setoran sampah, saldo poin, dan aktivitas terbaru"},
            {"Setor Sampah", "Catat hasil penimbangan sampah warga, poin dihitung otomatis"},
            {"Nasabah", "Kelola data warga nasabah dan pantau saldo poinnya"},
            {"Tukar Poin", "Proses penarikan poin menjadi uang tunai, sembako, atau pulsa"}
        };
        daftarMenu.get(idx).setSelected(true);
        lblJudulHalaman.setText(teks[idx][0]);
        lblSubHalaman.setText(teks[idx][1]);
        kartuHalaman.show(panelHalaman, kunci[idx]);
    }

    // =========================================================
    //                       DASHBOARD
    // =========================================================

    private JPanel buatHalamanDashboard() {
        JPanel hal = new JPanel(new BorderLayout(0, 18));
        hal.setOpaque(false);

        JPanel statistik = new JPanel(new GridLayout(1, 4, 16, 0));
        statistik.setOpaque(false);
        statistik.add(kartuNasabah);
        statistik.add(kartuSampah);
        statistik.add(kartuSaldo);
        statistik.add(kartuDitukar);
        hal.add(statistik, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 18, 0));
        bawah.setOpaque(false);

        // kartu rekap kategori
        PanelBulat rekap = new PanelBulat(18, Tema.KARTU, Tema.GARIS);
        rekap.setLayout(new BorderLayout(0, 16));
        rekap.setBorder(new EmptyBorder(20, 22, 20, 22));
        rekap.add(judulKartu("Rekap per Kategori", "Total berat & poin dari seluruh setoran"), BorderLayout.NORTH);
        panelRekap.setOpaque(false);
        JPanel isiRekap = new JPanel(new BorderLayout(0, 22));
        isiRekap.setOpaque(false);
        isiRekap.add(panelRekap, BorderLayout.NORTH);
        isiRekap.add(buatInfoTarif(), BorderLayout.CENTER);
        JPanel wadahRekap = new JPanel(new BorderLayout());
        wadahRekap.setOpaque(false);
        wadahRekap.add(isiRekap, BorderLayout.NORTH);
        rekap.add(wadahRekap, BorderLayout.CENTER);
        bawah.add(rekap);

        // kartu aktivitas terbaru
        PanelBulat aktivitas = new PanelBulat(18, Tema.KARTU, Tema.GARIS);
        aktivitas.setLayout(new BorderLayout(0, 12));
        aktivitas.setBorder(new EmptyBorder(20, 22, 20, 22));
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(judulKartu("Aktivitas Terbaru", "Setoran & penukaran poin paling akhir"), BorderLayout.WEST);
        PanelBulat pil = new PanelBulat(16, Tema.PRIMER_MUDA);
        pil.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pil.setBorder(new EmptyBorder(6, 12, 6, 12));
        pil.add(lblNasabahAktif);
        JPanel wadahPil = new JPanel(new GridBagLayout());
        wadahPil.setOpaque(false);
        wadahPil.add(pil);
        kepala.add(wadahPil, BorderLayout.EAST);
        aktivitas.add(kepala, BorderLayout.NORTH);
        panelAktivitas.setOpaque(false);
        panelAktivitas.setLayout(new BoxLayout(panelAktivitas, BoxLayout.Y_AXIS));
        JPanel wadahAkt = new JPanel(new BorderLayout());
        wadahAkt.setOpaque(false);
        wadahAkt.add(panelAktivitas, BorderLayout.NORTH);
        aktivitas.add(wadahAkt, BorderLayout.CENTER);
        bawah.add(aktivitas);

        hal.add(bawah, BorderLayout.CENTER);
        return hal;
    }

    private JPanel judulKartu(String judul, String sub) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(Tema.label(judul, Font.BOLD, 16, Tema.TEKS));
        p.add(Tema.label(sub, Font.PLAIN, 12, Tema.TEKS_SAMAR));
        return p;
    }

    /** Tabel kecil tarif poin per kg untuk tiap kategori. */
    private JPanel buatInfoTarif() {
        PanelBulat box = new PanelBulat(14, Tema.ZEBRA, Tema.GARIS);
        box.setLayout(new GridLayout(1, 3, 12, 0));
        box.setBorder(new EmptyBorder(12, 14, 12, 14));
        String[] kode = {"PLASTIK", "KERTAS", "LOGAM"};
        String[] nama = {"Plastik", "Kertas", "Logam"};
        for (int i = 0; i < kode.length; i++) {
            JPanel kol = new JPanel(new GridLayout(0, 1, 0, 2));
            kol.setOpaque(false);
            kol.add(Tema.label("TARIF " + nama[i].toUpperCase(), Font.BOLD, 11, Tema.warnaKategori(kode[i])));
            for (String jenis : KategoriSampah.daftarJenis(kode[i])) {      // for-each array
                int tarif = KategoriSampah.buat(kode[i], jenis, 1, false).getTarifPerKg();
                kol.add(Tema.label(jenis + ": " + Format.angka(tarif) + "/kg", Font.PLAIN, 11, Tema.TEKS_SAMAR));
            }
            box.add(kol);
        }
        return box;
    }

    private void muatDashboard() throws SQLException {
        ArrayList<Nasabah> semuaNasabah = sv.daftarNasabah("");
        HashMap<String, Pasangan<Double, Integer>> rekap = sv.rekapKategori();

        // statistik: Iterator menelusuri ArrayList nasabah
        int totalSaldo = 0;
        Iterator<Nasabah> it = semuaNasabah.iterator();
        while (it.hasNext()) {
            totalSaldo += it.next().getSaldoPoin();
        }
        double totalBerat = 0;
        int totalPoinSetor = 0;
        for (Pasangan<Double, Integer> p : rekap.values()) {        // for-each isi HashMap
            totalBerat += p.getKunci();
            totalPoinSetor += p.getNilai();
        }
        kartuNasabah.setNilai(semuaNasabah.size() + " warga");
        kartuSampah.setNilai(Format.kg(totalBerat));
        kartuSaldo.setNilai(Format.angka(totalSaldo));
        kartuDitukar.setNilai(Format.angka(totalPoinSetor - totalSaldo));

        // rekap per kategori
        panelRekap.removeAll();
        String[] kode = {"PLASTIK", "KERTAS", "LOGAM"};
        String[] nama = {"Plastik", "Kertas", "Logam"};
        for (int i = 0; i < kode.length; i++) {
            Pasangan<Double, Integer> p = rekap.get(kode[i]);
            double persen = totalBerat == 0 ? 0 : p.getKunci() / totalBerat;
            panelRekap.add(new BarisRekap(nama[i], Tema.warnaKategori(kode[i]),
                    p.getKunci(), p.getNilai(), persen));
        }

        // aktivitas terbaru dari LinkedList
        panelAktivitas.removeAll();
        LinkedList<Transaksi> terbaru = sv.aktivitasTerbaru(7);
        if (terbaru.isEmpty()) {
            panelAktivitas.add(Tema.label("Belum ada transaksi.", Font.PLAIN, 13, Tema.TEKS_SAMAR));
        }
        for (Transaksi t : terbaru) {
            panelAktivitas.add(new BarisAktivitas(t));
        }
        lblNasabahAktif.setText(sv.nasabahAktif(7).size() + " nasabah aktif 7 hari terakhir");
        lblNasabahAktif.setFont(Tema.font(Font.BOLD, 12));
        lblNasabahAktif.setForeground(Tema.PRIMER_GELAP);
        panelRekap.revalidate();
        panelRekap.repaint();
        panelAktivitas.revalidate();
        panelAktivitas.repaint();
    }

    // =========================================================
    //                     HALAMAN SETOR SAMPAH
    // =========================================================

    private JPanel buatHalamanSetor() {
        Tema.gayaCombo(cbNasabahSetor);
        Tema.gayaCombo(cbJenis);
        Tema.gayaSpinner(spBerat);

        Form f = new Form();
        f.judul(lblJudulSetor, lblSubSetor);
        f.field("Nasabah", cbNasabahSetor);
        f.field("Kategori Sampah", segmen(segPlastik, segKertas, segLogam));
        f.dua("Jenis Sampah", cbJenis, "Berat (kg)", spBerat);
        f.baris(lblTarif, 12);
        f.baris(sakelarBaris("Bersih & terpilah", lblAturan, swBersih), 12);
        f.field("Catatan (opsional)", txtCatatanSetor);

        JPanel ringkasan = kotakRingkasan("POIN DIDAPAT", lblPoinSetor, badgeKategori,
                "Nilai rupiah", lblRupiahSetor);
        JTable t = gayaTabel(tabelSetor);
        t.getColumnModel().getColumn(0).setCellRenderer(new RendererTabel.Teks(true, Tema.PRIMER, SwingConstants.LEFT));
        t.getColumnModel().getColumn(1).setCellRenderer(new RendererTabel.DuaBaris(Tema.TEKS_SAMAR));
        t.getColumnModel().getColumn(2).setCellRenderer(new RendererTabel.Pil());
        t.getColumnModel().getColumn(3).setCellRenderer(new RendererTabel.DuaBaris(Tema.TEKS_SAMAR));
        t.getColumnModel().getColumn(4).setCellRenderer(new RendererTabel.Teks(true, Tema.PRIMER_GELAP, SwingConstants.RIGHT));
        t.getColumnModel().getColumn(5).setCellRenderer(new RendererTabel.Teks(false, Tema.TEKS_SAMAR, SwingConstants.LEFT));
        lebarKolom(t, 100, 140, 95, 140, 100, 110);

        Tema.gayaCombo(cbFilterKategori);
        cbFilterKategori.setPreferredSize(new Dimension(175, 40));
        txtCariSetor.setPreferredSize(new Dimension(190, 40));
        return halamanCrud(f.kartu(ringkasan, aksiSetor),
                kartuTabel("Riwayat Setoran", lblJumlahSetor, t, txtCariSetor, cbFilterKategori));
    }

    private void muatSetoran() throws SQLException {
        String kategori = null;
        int idx = cbFilterKategori.getSelectedIndex();
        if (idx == 1) kategori = "PLASTIK";
        if (idx == 2) kategori = "KERTAS";
        if (idx == 3) kategori = "LOGAM";
        dataSetoran = sv.daftarSetoran(txtCariSetor.getText(), kategori);

        modelSetor.setRowCount(0);
        double totalKg = 0;
        for (Setoran s : dataSetoran) {                         // for-each
            KategoriSampah k = s.getSampah();
            modelSetor.addRow(new Object[]{
                s.getKode(),
                s.getNamaNasabah() + "\n" + s.getKodeNasabah(),
                k.getNama(),
                k.getJenis() + "\n" + Format.kg(k.getBeratKg()) + (k.isBersih() ? "  •  bersih" : "  •  campur"),
                "+" + Format.angka(s.getPerubahanPoin()),          // polymorphism
                Format.tanggalSingkat(s.getTanggal())
            });
            totalKg += k.getBeratKg();
        }
        lblJumlahSetor.setText(dataSetoran.size() + " setoran  •  " + Format.kg(totalKg));
        lblJumlahSetor.setToolTipText("Total poin: " + Format.poin(BankSampahService.totalPerubahanPoin(dataSetoran)));
    }

    private void pilihKategori(String kode) {
        kategoriDipilih = kode;
        segPlastik.setSelected("PLASTIK".equals(kode));
        segKertas.setSelected("KERTAS".equals(kode));
        segLogam.setSelected("LOGAM".equals(kode));
        boolean lama = sedangMuat;
        sedangMuat = true;
        cbJenis.removeAllItems();
        for (String j : KategoriSampah.daftarJenis(kode)) cbJenis.addItem(j);
        sedangMuat = lama;
        pratinjauSetor();
    }

    /** Objek sampah dari isi form -> tipe induk KategoriSampah (polymorphism). */
    private KategoriSampah sampahDariForm() {
        return KategoriSampah.buat(kategoriDipilih, (String) cbJenis.getSelectedItem(),
                ((Number) spBerat.getValue()).doubleValue(), swBersih.isSelected());
    }

    private Setoran setoranDariForm(String kode) {
        Nasabah n = (Nasabah) cbNasabahSetor.getSelectedItem();
        if (n == null) throw new IllegalArgumentException("Pilih nasabah terlebih dahulu.");
        Setoran s = new Setoran(kode, n.getId(), sampahDariForm());
        s.setCatatan(txtCatatanSetor.getText());
        return s;
    }

    private void pratinjauSetor() {
        if (sedangMuat || cbJenis.getSelectedItem() == null) return;
        try {
            KategoriSampah k = sampahDariForm();
            lblPoinSetor.setText(Format.angka(k.konversiPoin()));
            lblRupiahSetor.setText(Format.rupiah(k.getNilaiRupiah()));
            lblTarif.setText("Tarif " + Format.angka(k.getTarifPerKg()) + " poin/kg  •  " + k.getNama());
            lblAturan.setText(k.getAturanKonversi());
            badgeKategori.set(k.getNama(), RendererTabel.warnaUntuk(k.getNama()));
        } catch (IllegalArgumentException ex) {
            lblPoinSetor.setText("-");
            lblRupiahSetor.setText("-");
        }
    }

    private void simpanSetoranBaru() {
        try {
            Setoran s = setoranDariForm(sv.kodeSetoranBaru());
            sv.simpanSetoran(s, null);
            bersihkanSetor();
            muatSemua();
            Toast.tampil(this, s.getKode() + " tersimpan  •  +" + Format.poin(s.getPerubahanPoin()), true);
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan setoran", ex);
        }
    }

    private void ubahSetoran() {
        if (setoranTerpilih == null) return;
        try {
            Setoran baru = setoranDariForm(setoranTerpilih.getKode());
            baru.setId(setoranTerpilih.getId());
            baru.setTanggal(setoranTerpilih.getTanggal());
            sv.simpanSetoran(baru, setoranTerpilih);
            String kode = baru.getKode();
            muatSemua();
            pilihBaris(tabelSetor, kodeSetoran(), kode);
            Toast.tampil(this, kode + " berhasil diperbarui", true);
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal memperbarui setoran", ex);
        }
    }

    private void hapusSetoran() {
        if (setoranTerpilih == null) return;
        if (!konfirmasi("Hapus setoran " + setoranTerpilih.getKode() + " milik "
                + setoranTerpilih.getNamaNasabah() + "?\nPoin nasabah akan berkurang "
                + Format.angka(setoranTerpilih.getPerubahanPoin()) + ".")) return;
        try {
            String kode = setoranTerpilih.getKode();
            sv.hapusSetoran(setoranTerpilih);
            bersihkanSetor();
            muatSemua();
            Toast.tampil(this, kode + " dihapus", true);
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus setoran", ex);
        }
    }

    private void pilihBarisSetor() {
        int v = tabelSetor.getSelectedRow();
        if (v < 0) return;
        setoranTerpilih = dataSetoran.get(tabelSetor.convertRowIndexToModel(v));
        KategoriSampah k = setoranTerpilih.getSampah();
        lblJudulSetor.setText("Edit Setoran " + setoranTerpilih.getKode());
        lblSubSetor.setText("Dicatat " + Format.tanggal(setoranTerpilih.getTanggal()));
        pilihNasabahDiCombo(cbNasabahSetor, setoranTerpilih.getNasabahId());
        sedangMuat = true;
        pilihKategori(k.getKode());
        sedangMuat = true;
        cbJenis.setSelectedItem(k.getJenis());
        spBerat.setValue(k.getBeratKg());
        swBersih.setSelected(k.isBersih());
        txtCatatanSetor.setText(setoranTerpilih.getCatatan() == null ? "" : setoranTerpilih.getCatatan());
        sedangMuat = false;
        susunAksi(aksiSetor, true, btnSetorBaru, btnSetorSimpan, btnSetorHapus, btnSetorBatal);
        pratinjauSetor();
    }

    private void bersihkanSetor() {
        setoranTerpilih = null;
        tabelSetor.clearSelection();
        lblJudulSetor.setText("Setoran Baru");
        lblSubSetor.setText("Timbang sampah, pilih kategori, poin dihitung otomatis");
        sedangMuat = true;
        spBerat.setValue(1.0);
        swBersih.setSelected(true);
        txtCatatanSetor.setText("");
        sedangMuat = false;
        pilihKategori("PLASTIK");
        susunAksi(aksiSetor, false, btnSetorBaru, btnSetorSimpan, btnSetorHapus, btnSetorBatal);
    }

    private ArrayList<String> kodeSetoran() {
        ArrayList<String> kode = new ArrayList<>();
        for (Setoran s : dataSetoran) kode.add(s.getKode());
        return kode;
    }

    // =========================================================
    //                       HALAMAN NASABAH
    // =========================================================

    private JPanel buatHalamanNasabah() {
        Form f = new Form();
        f.judul(lblJudulNasabah, lblSubNasabah);
        f.field("Nama Lengkap", txtNama);
        f.field("No. HP", txtHp);
        f.field("Alamat (RT/RW, Kelurahan)", txtAlamat);

        JPanel ringkasan = kotakRingkasan("SALDO POIN", lblSaldoNasabah, null, "Total setoran", lblInfoNasabah);
        JTable t = gayaTabel(tabelNasabah);
        t.getColumnModel().getColumn(0).setCellRenderer(new RendererTabel.Teks(true, Tema.PRIMER, SwingConstants.LEFT));
        t.getColumnModel().getColumn(1).setCellRenderer(new RendererTabel.DuaBaris(Tema.TEKS_SAMAR));
        t.getColumnModel().getColumn(2).setCellRenderer(new RendererTabel.Teks(false, Tema.TEKS_SAMAR, SwingConstants.LEFT));
        t.getColumnModel().getColumn(3).setCellRenderer(new RendererTabel.Teks(false, Tema.TEKS, SwingConstants.RIGHT));
        t.getColumnModel().getColumn(4).setCellRenderer(new RendererTabel.Teks(true, Tema.PRIMER_GELAP, SwingConstants.RIGHT));
        t.getColumnModel().getColumn(5).setCellRenderer(new RendererTabel.Teks(false, Tema.TEKS_SAMAR, SwingConstants.LEFT));
        lebarKolom(t, 100, 150, 160, 95, 95, 95);
        txtCariNasabah.setPreferredSize(new Dimension(280, 40));
        return halamanCrud(f.kartu(ringkasan, aksiNasabah),
                kartuTabel("Daftar Nasabah", lblJumlahNasabah, t, txtCariNasabah));
    }

    private void muatNasabah() throws SQLException {
        dataNasabah = sv.daftarNasabah(txtCariNasabah.getText());
        modelNasabah.setRowCount(0);
        for (Nasabah n : dataNasabah) {
            modelNasabah.addRow(new Object[]{
                n.getKode(), n.getNama() + "\n" + n.getNoHp(), n.getAlamat(),
                Format.kg(n.getTotalBeratKg()), Format.angka(n.getSaldoPoin()),
                Format.tanggalSingkat(n.getTanggalDaftar())
            });
        }
        lblJumlahNasabah.setText(dataNasabah.size() + " nasabah ditemukan");
    }

    private Nasabah nasabahDariForm(String kode) {
        return new Nasabah(kode, txtNama.getText(), txtHp.getText(), txtAlamat.getText());
    }

    private void simpanNasabahBaru() {
        try {
            Nasabah n = nasabahDariForm(sv.kodeNasabahBaru());
            sv.simpanNasabah(n, true);
            bersihkanNasabah();
            muatSemua();
            Toast.tampil(this, n.getNama() + " terdaftar sebagai " + n.getKode(), true);
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal menyimpan nasabah", ex);
        }
    }

    private void ubahNasabah() {
        if (nasabahTerpilih == null) return;
        try {
            Nasabah n = nasabahDariForm(nasabahTerpilih.getKode());
            n.setId(nasabahTerpilih.getId());
            sv.simpanNasabah(n, false);
            muatSemua();
            pilihBaris(tabelNasabah, kodeNasabah(), n.getKode());
            Toast.tampil(this, "Data " + n.getNama() + " diperbarui", true);
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal memperbarui nasabah", ex);
        }
    }

    private void hapusNasabah() {
        if (nasabahTerpilih == null) return;
        if (!konfirmasi("Hapus nasabah " + nasabahTerpilih.getNama() + " (" + nasabahTerpilih.getKode() + ")?\n"
                + "Semua setoran & penukaran poin miliknya ikut terhapus.")) return;
        try {
            String nama = nasabahTerpilih.getNama();
            sv.hapusNasabah(nasabahTerpilih);
            bersihkanNasabah();
            muatSemua();
            Toast.tampil(this, nama + " dihapus", true);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus nasabah", ex);
        }
    }

    private void tampilkanMutasi() {
        if (nasabahTerpilih == null) return;
        try {
            new MutasiDialog(this, nasabahTerpilih, sv.riwayatTransaksi(nasabahTerpilih.getId())).setVisible(true);
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat mutasi", ex);
        }
    }

    private void pilihBarisNasabah() {
        int v = tabelNasabah.getSelectedRow();
        if (v < 0) return;
        nasabahTerpilih = dataNasabah.get(tabelNasabah.convertRowIndexToModel(v));
        lblJudulNasabah.setText("Edit Nasabah " + nasabahTerpilih.getKode());
        lblSubNasabah.setText("Terdaftar " + Format.tanggal(nasabahTerpilih.getTanggalDaftar()));
        txtNama.setText(nasabahTerpilih.getNama());
        txtHp.setText(nasabahTerpilih.getNoHp());
        txtAlamat.setText(nasabahTerpilih.getAlamat());
        lblSaldoNasabah.setText(Format.angka(nasabahTerpilih.getSaldoPoin()));
        lblInfoNasabah.setText(Format.kg(nasabahTerpilih.getTotalBeratKg()));
        susunAksi(aksiNasabah, true, btnNasabahBaru, btnNasabahSimpan, btnNasabahMutasi, btnNasabahHapus,
                btnNasabahBatal);
    }

    private void bersihkanNasabah() {
        nasabahTerpilih = null;
        tabelNasabah.clearSelection();
        lblJudulNasabah.setText("Nasabah Baru");
        lblSubNasabah.setText("Daftarkan warga agar bisa menabung sampah");
        txtNama.setText("");
        txtHp.setText("");
        txtAlamat.setText("");
        lblSaldoNasabah.setText("0");
        lblInfoNasabah.setText("0,0 kg");
        susunAksi(aksiNasabah, false, btnNasabahBaru, btnNasabahSimpan, btnNasabahMutasi, btnNasabahHapus,
                btnNasabahBatal);
    }

    private ArrayList<String> kodeNasabah() {
        ArrayList<String> kode = new ArrayList<>();
        for (Nasabah n : dataNasabah) kode.add(n.getKode());
        return kode;
    }

    // =========================================================
    //                       HALAMAN TUKAR POIN
    // =========================================================

    private JPanel buatHalamanTukar() {
        Tema.gayaCombo(cbNasabahTukar);
        btnTukarStruk.setBorder(new EmptyBorder(10, 6, 10, 6));
        spPoin.setEditor(new JSpinner.NumberEditor(spPoin, "#,##0"));
        Tema.gayaSpinner(spPoin);

        // kotak saldo tersedia
        PanelBulat saldo = new PanelBulat(12, Tema.ZEBRA, Tema.GARIS);
        saldo.setLayout(new BorderLayout());
        saldo.setBorder(new EmptyBorder(10, 14, 10, 14));
        saldo.add(Tema.label("Saldo tersedia", Font.PLAIN, 12, Tema.TEKS_SAMAR), BorderLayout.WEST);
        JPanel kananSaldo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        kananSaldo.setOpaque(false);
        kananSaldo.add(lblSaldoTersedia);
        kananSaldo.add(Tema.label("poin", Font.PLAIN, 12, Tema.TEKS_SAMAR));
        saldo.add(kananSaldo, BorderLayout.EAST);

        JPanel poin = new JPanel(new BorderLayout(8, 0));
        poin.setOpaque(false);
        poin.add(spPoin, BorderLayout.CENTER);
        btnSemuaSaldo.setBorder(new EmptyBorder(8, 14, 8, 14));
        poin.add(btnSemuaSaldo, BorderLayout.EAST);

        Form f = new Form();
        f.judul(lblJudulTukar, lblSubTukar);
        f.field("Nasabah", cbNasabahTukar);
        f.baris(saldo, 12);
        f.field("Tukar Menjadi", segmen(segTunai, segSembako, segPulsa));
        f.field("Jumlah Poin", poin);
        f.baris(lblInfoJenis, 12);
        f.field("Catatan (opsional)", txtCatatanTukar);

        JPanel ringkasan = kotakRingkasan("NILAI DITERIMA", lblNilaiTukar, null, "Sisa saldo", lblSisaSaldo);
        JTable t = gayaTabel(tabelTukar);
        t.getColumnModel().getColumn(0).setCellRenderer(new RendererTabel.Teks(true, Tema.PRIMER, SwingConstants.LEFT));
        t.getColumnModel().getColumn(1).setCellRenderer(new RendererTabel.DuaBaris(Tema.TEKS_SAMAR));
        t.getColumnModel().getColumn(2).setCellRenderer(new RendererTabel.Pil());
        t.getColumnModel().getColumn(3).setCellRenderer(new RendererTabel.Teks(true, Tema.BAHAYA, SwingConstants.RIGHT));
        t.getColumnModel().getColumn(4).setCellRenderer(new RendererTabel.Teks(true, Tema.TEKS, SwingConstants.RIGHT));
        t.getColumnModel().getColumn(5).setCellRenderer(new RendererTabel.Teks(false, Tema.TEKS_SAMAR, SwingConstants.LEFT));
        lebarKolom(t, 100, 150, 110, 90, 105, 110);

        cbFilterJenisTukar.addItem("Semua Jenis");
        for (Penarikan.JenisPenukaran j : Penarikan.JenisPenukaran.values()) cbFilterJenisTukar.addItem(j);
        Tema.gayaCombo(cbFilterJenisTukar);
        cbFilterJenisTukar.setPreferredSize(new Dimension(150, 40));
        txtCariTukar.setPreferredSize(new Dimension(200, 40));
        return halamanCrud(f.kartu(ringkasan, aksiTukar),
                kartuTabel("Riwayat Penukaran", lblJumlahTukar, t, txtCariTukar, cbFilterJenisTukar));
    }

    private void muatTukar() throws SQLException {
        Object pilih = cbFilterJenisTukar.getSelectedItem();
        Penarikan.JenisPenukaran jenis = pilih instanceof Penarikan.JenisPenukaran
                ? (Penarikan.JenisPenukaran) pilih : null;
        dataTukar = sv.daftarPenarikan(txtCariTukar.getText(), jenis);
        modelTukar.setRowCount(0);
        double totalNilai = 0;
        for (Penarikan p : dataTukar) {
            modelTukar.addRow(new Object[]{
                p.getKode(), p.getNamaNasabah() + "\n" + p.getKodeNasabah(), p.getJenis().getLabel(),
                Format.angka(p.getPerubahanPoin()),                       // negatif (polymorphism)
                Format.rupiah(p.getNilaiRupiah()), Format.tanggalSingkat(p.getTanggal())
            });
            totalNilai += p.getNilaiRupiah();
        }
        lblJumlahTukar.setText(dataTukar.size() + " penukaran  •  " + Format.rupiah(totalNilai));
        lblJumlahTukar.setToolTipText("Total poin ditukar: "
                + Format.poin(-BankSampahService.totalPerubahanPoin(dataTukar)));
    }

    private Penarikan.JenisPenukaran jenisDipilih() {
        if (segSembako.isSelected()) return Penarikan.JenisPenukaran.SEMBAKO;
        if (segPulsa.isSelected()) return Penarikan.JenisPenukaran.PULSA;
        return Penarikan.JenisPenukaran.TUNAI;
    }

    private void pilihJenisTukar(Penarikan.JenisPenukaran j) {
        segTunai.setSelected(j == Penarikan.JenisPenukaran.TUNAI);
        segSembako.setSelected(j == Penarikan.JenisPenukaran.SEMBAKO);
        segPulsa.setSelected(j == Penarikan.JenisPenukaran.PULSA);
        pratinjauTukar();
    }

    private int saldoTersediaForm() {
        Nasabah n = (Nasabah) cbNasabahTukar.getSelectedItem();
        if (n == null) return 0;
        int saldo = n.getSaldoPoin();
        if (tukarTerpilih != null && tukarTerpilih.getNasabahId() == n.getId()) {
            saldo += tukarTerpilih.getJumlahPoin();   // poin lama dikembalikan dulu saat edit
        }
        return saldo;
    }

    private void pratinjauTukar() {
        if (sedangMuat) return;
        Penarikan.JenisPenukaran j = jenisDipilih();
        int saldo = saldoTersediaForm();
        int poin = ((Number) spPoin.getValue()).intValue();
        lblSaldoTersedia.setText(Format.angka(saldo));
        lblInfoJenis.setText("Minimal " + Format.poin(j.getMinimalPoin())
                + (j.getKurs() > 1 ? "  •  bonus " + Math.round((j.getKurs() - 1) * 100) + "% nilai sembako" : "  •  1 poin = Rp 1"));
        lblNilaiTukar.setText(Format.rupiah(poin * Konversi.NILAI_RUPIAH_PER_POIN * j.getKurs()));
        int sisa = saldo - poin;
        lblSisaSaldo.setText(Format.poin(sisa));
        lblSisaSaldo.setForeground(sisa < 0 ? Tema.BAHAYA : Tema.TEKS);
    }

    private Penarikan tukarDariForm(String kode) {
        Nasabah n = (Nasabah) cbNasabahTukar.getSelectedItem();
        if (n == null) throw new IllegalArgumentException("Pilih nasabah terlebih dahulu.");
        Penarikan p = new Penarikan(kode, n.getId(), jenisDipilih(), ((Number) spPoin.getValue()).intValue());
        p.setCatatan(txtCatatanTukar.getText());
        return p;
    }

    private void simpanTukarBaru() {
        try {
            Penarikan p = tukarDariForm(sv.kodePenarikanBaru());
            Nasabah n = (Nasabah) cbNasabahTukar.getSelectedItem();   // sudah divalidasi di tukarDariForm
            if (!konfirmasi("Tukar " + Format.poin(p.getJumlahPoin()) + " menjadi " + p.getJenis().getLabel()
                    + " senilai " + Format.rupiah(p.getNilaiRupiah()) + "?")) return;
            sv.simpanPenarikan(p, null);
            p.setNamaNasabah(n.getNama());
            p.setKodeNasabah(n.getKode());
            bersihkanTukar();
            muatSemua();
            Toast.tampil(this, p.getKode() + " berhasil  •  " + Format.rupiah(p.getNilaiRupiah()), true);
            tampilkanStruk(p);                       // langsung tampilkan struk untuk dicetak
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal memproses penukaran", ex);
        }
    }

    private void ubahTukar() {
        if (tukarTerpilih == null) return;
        try {
            Penarikan p = tukarDariForm(tukarTerpilih.getKode());
            p.setId(tukarTerpilih.getId());
            p.setTanggal(tukarTerpilih.getTanggal());
            sv.simpanPenarikan(p, tukarTerpilih);
            muatSemua();
            pilihBaris(tabelTukar, kodeTukar(), p.getKode());
            Toast.tampil(this, p.getKode() + " berhasil diperbarui", true);
        } catch (IllegalArgumentException ex) {
            Toast.tampil(this, ex.getMessage(), false);
        } catch (SQLException ex) {
            tampilkanError("Gagal memperbarui penukaran", ex);
        }
    }

    private void hapusTukar() {
        if (tukarTerpilih == null) return;
        if (!konfirmasi("Batalkan penukaran " + tukarTerpilih.getKode() + "?\n"
                + Format.poin(tukarTerpilih.getJumlahPoin()) + " akan dikembalikan ke saldo "
                + tukarTerpilih.getNamaNasabah() + ".")) return;
        try {
            String kode = tukarTerpilih.getKode();
            sv.hapusPenarikan(tukarTerpilih);
            bersihkanTukar();
            muatSemua();
            Toast.tampil(this, kode + " dibatalkan, poin dikembalikan", true);
        } catch (SQLException ex) {
            tampilkanError("Gagal menghapus penukaran", ex);
        }
    }

    /** Buka pratinjau struk untuk satu penukaran (saldo sesudah transaksi dihitung dari riwayat). */
    private void tampilkanStruk(Penarikan p) {
        try {
            int saldoSetelah = sv.saldoSetelah(p);
            new StrukDialog(this, Struk.penukaran(p, saldoSetelah, admin.getNamaLengkap())).setVisible(true);
        } catch (SQLException ex) {
            tampilkanError("Gagal menyiapkan struk", ex);
        }
    }

    private void cetakStrukTerpilih() {
        if (tukarTerpilih != null) tampilkanStruk(tukarTerpilih);
    }

    private void pilihBarisTukar() {
        int v = tabelTukar.getSelectedRow();
        if (v < 0) return;
        tukarTerpilih = dataTukar.get(tabelTukar.convertRowIndexToModel(v));
        lblJudulTukar.setText("Edit Penukaran " + tukarTerpilih.getKode());
        lblSubTukar.setText("Diproses " + Format.tanggal(tukarTerpilih.getTanggal()));
        sedangMuat = true;
        pilihNasabahDiCombo(cbNasabahTukar, tukarTerpilih.getNasabahId());
        spPoin.setValue(tukarTerpilih.getJumlahPoin());
        txtCatatanTukar.setText(tukarTerpilih.getCatatan() == null ? "" : tukarTerpilih.getCatatan());
        sedangMuat = false;
        pilihJenisTukar(tukarTerpilih.getJenis());
        susunAksi(aksiTukar, true, btnTukarBaru, btnTukarSimpan, btnTukarStruk, btnTukarHapus, btnTukarBatal);
    }

    private void bersihkanTukar() {
        tukarTerpilih = null;
        tabelTukar.clearSelection();
        lblJudulTukar.setText("Penukaran Baru");
        lblSubTukar.setText("Tukarkan saldo poin nasabah");
        sedangMuat = true;
        spPoin.setValue(10000);
        txtCatatanTukar.setText("");
        sedangMuat = false;
        pilihJenisTukar(Penarikan.JenisPenukaran.TUNAI);
        susunAksi(aksiTukar, false, btnTukarBaru, btnTukarSimpan, btnTukarStruk, btnTukarHapus, btnTukarBatal);
    }

    private ArrayList<String> kodeTukar() {
        ArrayList<String> kode = new ArrayList<>();
        for (Penarikan p : dataTukar) kode.add(p.getKode());
        return kode;
    }

    // =========================================================
    //                   EVENT & MUAT ULANG DATA
    // =========================================================

    private void pasangEvent() {
        // setor
        segPlastik.addActionListener(e -> pilihKategori("PLASTIK"));
        segKertas.addActionListener(e -> pilihKategori("KERTAS"));
        segLogam.addActionListener(e -> pilihKategori("LOGAM"));
        cbJenis.addActionListener(e -> pratinjauSetor());
        spBerat.addChangeListener(e -> pratinjauSetor());
        swBersih.addActionListener(e -> pratinjauSetor());
        btnSetorBaru.addActionListener(e -> simpanSetoranBaru());
        btnSetorSimpan.addActionListener(e -> ubahSetoran());
        btnSetorHapus.addActionListener(e -> hapusSetoran());
        btnSetorBatal.addActionListener(e -> bersihkanSetor());
        saatDiketik(txtCariSetor, this::muatSetoranAman);
        cbFilterKategori.addActionListener(e -> muatSetoranAman());
        tabelSetor.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMuat) pilihBarisSetor();
        });

        // nasabah
        btnNasabahBaru.addActionListener(e -> simpanNasabahBaru());
        btnNasabahSimpan.addActionListener(e -> ubahNasabah());
        btnNasabahHapus.addActionListener(e -> hapusNasabah());
        btnNasabahMutasi.addActionListener(e -> tampilkanMutasi());
        btnNasabahBatal.addActionListener(e -> bersihkanNasabah());
        saatDiketik(txtCariNasabah, this::muatNasabahAman);
        tabelNasabah.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMuat) pilihBarisNasabah();
        });

        // tukar
        segTunai.addActionListener(e -> pratinjauTukar());
        segSembako.addActionListener(e -> pratinjauTukar());
        segPulsa.addActionListener(e -> pratinjauTukar());
        cbNasabahTukar.addActionListener(e -> pratinjauTukar());
        spPoin.addChangeListener(e -> pratinjauTukar());
        btnSemuaSaldo.addActionListener(e -> spPoin.setValue(saldoTersediaForm()));
        btnTukarBaru.addActionListener(e -> simpanTukarBaru());
        btnTukarSimpan.addActionListener(e -> ubahTukar());
        btnTukarStruk.addActionListener(e -> cetakStrukTerpilih());
        btnTukarHapus.addActionListener(e -> hapusTukar());
        btnTukarBatal.addActionListener(e -> bersihkanTukar());
        saatDiketik(txtCariTukar, this::muatTukarAman);
        cbFilterJenisTukar.addActionListener(e -> muatTukarAman());
        tabelTukar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMuat) pilihBarisTukar();
        });
        // klik dua kali baris riwayat = buka struk
        tabelTukar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabelTukar.rowAtPoint(e.getPoint()) >= 0) cetakStrukTerpilih();
            }
        });
    }

    /** READ ulang semua data setelah ada perubahan. */
    private void muatSemua() {
        try {
            sedangMuat = true;
            muatComboNasabah();
            muatSetoran();
            muatNasabah();
            muatTukar();
            muatDashboard();
        } catch (SQLException ex) {
            tampilkanError("Gagal memuat data", ex);
        } finally {
            sedangMuat = false;
        }
        pratinjauSetor();
        pratinjauTukar();
    }

    private void muatComboNasabah() throws SQLException {
        ArrayList<Nasabah> semua = sv.daftarNasabah("");
        isiCombo(cbNasabahSetor, semua);
        isiCombo(cbNasabahTukar, semua);
    }

    private void isiCombo(JComboBox<Nasabah> cb, ArrayList<Nasabah> daftar) {
        Nasabah lama = (Nasabah) cb.getSelectedItem();
        cb.removeAllItems();
        for (Nasabah n : daftar) cb.addItem(n);
        if (lama != null) pilihNasabahDiCombo(cb, lama.getId());
    }

    private void pilihNasabahDiCombo(JComboBox<Nasabah> cb, int id) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).getId() == id) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }

    private void muatSetoranAman() {
        if (sedangMuat) return;
        try { muatSetoran(); } catch (SQLException ex) { tampilkanError("Gagal memuat setoran", ex); }
    }

    private void muatNasabahAman() {
        if (sedangMuat) return;
        try { muatNasabah(); } catch (SQLException ex) { tampilkanError("Gagal memuat nasabah", ex); }
    }

    private void muatTukarAman() {
        if (sedangMuat) return;
        try { muatTukar(); } catch (SQLException ex) { tampilkanError("Gagal memuat penukaran", ex); }
    }

    // =========================================================
    //                   HELPER TATA LETAK
    // =========================================================

    private static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private JTable gayaTabel(JTable t) {
        t.setRowHeight(52);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(243, 244, 246));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setBackground(Tema.KARTU);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new RendererTabel.Header());
        t.getTableHeader().setPreferredSize(new Dimension(0, 40));
        t.setDefaultRenderer(Object.class, new RendererTabel.Teks());
        return t;
    }

    private void lebarKolom(JTable t, int... lebar) {
        for (int i = 0; i < lebar.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private JPanel halamanCrud(JComponent kartuForm, JComponent kartuTabel) {
        JPanel hal = new JPanel(new BorderLayout(18, 0));
        hal.setOpaque(false);
        hal.add(kartuForm, BorderLayout.WEST);
        hal.add(kartuTabel, BorderLayout.CENTER);
        return hal;
    }

    private JComponent kartuTabel(String judul, JLabel lblJumlah, JTable tabel, JComponent... alat) {
        PanelBulat kartu = new PanelBulat(18, Tema.KARTU, Tema.GARIS);
        kartu.setLayout(new BorderLayout());
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(18, 20, 14, 20));
        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        kiri.add(Tema.label(judul, Font.BOLD, 17, Tema.TEKS));
        kiri.add(lblJumlah);
        toolbar.add(kiri, BorderLayout.WEST);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        for (JComponent c : alat) {
            if (c.getPreferredSize().height < 40) c.setPreferredSize(new Dimension(c.getPreferredSize().width, 40));
            kanan.add(c);
        }
        toolbar.add(kanan, BorderLayout.EAST);
        kartu.add(toolbar, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(tabel);
        Tema.gayaScroll(sp);
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.setBorder(new EmptyBorder(0, 1, 14, 1));
        wadah.add(sp, BorderLayout.CENTER);
        kartu.add(wadah, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel segmen(TombolSegmen... tombol) {
        PanelBulat seg = new PanelBulat(12, new Color(243, 244, 246));
        seg.setLayout(new GridLayout(1, tombol.length, 4, 0));
        seg.setBorder(new EmptyBorder(4, 4, 4, 4));
        ButtonGroup g = new ButtonGroup();
        for (TombolSegmen t : tombol) {
            g.add(t);
            seg.add(t);
        }
        return seg;
    }

    private JPanel sakelarBaris(String judul, JLabel keterangan, Sakelar sw) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(Tema.label(judul, Font.BOLD, 13, Tema.TEKS));
        teks.add(keterangan);
        p.add(teks, BorderLayout.CENTER);
        p.add(sw, BorderLayout.EAST);
        return p;
    }

    /** Kotak ringkasan berwarna di bagian bawah form. */
    private JPanel kotakRingkasan(String judul, JLabel nilaiBesar, Badge badge, String labelBawah, JLabel nilaiBawah) {
        PanelBulat box = new PanelBulat(14, Tema.PRIMER_MUDA);
        box.setLayout(new GridBagLayout());
        box.setBorder(new EmptyBorder(12, 16, 12, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; g.weightx = 1;
        box.add(Tema.label(judul, Font.BOLD, 11, Tema.TEKS_SAMAR), g);
        g.gridy = 1; g.insets = new Insets(0, 0, 6, 0);
        box.add(nilaiBesar, g);
        if (badge != null) {
            g.gridx = 1; g.weightx = 0; g.anchor = GridBagConstraints.EAST;
            box.add(badge, g);
        }
        g.gridy = 2; g.gridx = 0; g.weightx = 1; g.insets = new Insets(0, 0, 0, 0);
        g.anchor = GridBagConstraints.WEST;
        box.add(Tema.label(labelBawah, Font.PLAIN, 12, Tema.TEKS_SAMAR), g);
        g.gridx = 1; g.weightx = 0; g.anchor = GridBagConstraints.EAST;
        box.add(nilaiBawah, g);
        return box;
    }

    /** Susun tombol aksi: mode baru = 1 tombol besar; mode edit = tombol-tombol lainnya. */
    private void susunAksi(JPanel panel, boolean edit, TombolModern baru, TombolModern... lain) {
        panel.removeAll();
        panel.setOpaque(false);
        if (!edit) {
            panel.setLayout(new GridLayout(1, 1));
            panel.add(baru);
        } else {
            int baris2 = lain.length - 1;
            panel.setLayout(new GridLayout(2, 1, 0, 8));
            JPanel b1 = new JPanel(new GridLayout(1, 1));
            b1.setOpaque(false);
            b1.add(lain[0]);
            JPanel b2 = new JPanel(new GridLayout(1, baris2, 8, 0));
            b2.setOpaque(false);
            for (int i = 1; i < lain.length; i++) b2.add(lain[i]);
            panel.add(b1);
            panel.add(b2);
        }
        panel.revalidate();
        panel.repaint();
    }

    private void pilihBaris(JTable t, ArrayList<String> kode, String dicari) {
        int i = kode.indexOf(dicari);
        if (i >= 0) {
            int v = t.convertRowIndexToView(i);
            t.setRowSelectionInterval(v, v);
            t.scrollRectToVisible(t.getCellRect(v, 0, true));
        }
    }

    private void saatDiketik(JTextField f, Runnable aksi) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aksi.run(); }
            @Override public void removeUpdate(DocumentEvent e) { aksi.run(); }
            @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
        });
    }

    private boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void tampilkanError(String judul, Exception ex) {
        JOptionPane.showMessageDialog(this, judul + ":\n" + ex.getMessage(),
                "Error Database", JOptionPane.ERROR_MESSAGE);
    }

    /** Penyusun form dengan GridBagLayout: label di atas input. */
    private static class Form {
        private final JPanel isi = new JPanel(new GridBagLayout());
        private final GridBagConstraints g = new GridBagConstraints();
        private int y = 0;

        Form() {
            isi.setOpaque(false);
            isi.setBorder(new EmptyBorder(18, 22, 6, 22));
            g.gridx = 0;
            g.gridwidth = 2;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.NORTHWEST;
        }

        void judul(JLabel judul, JLabel sub) {
            g.gridy = y++; g.insets = new Insets(0, 0, 2, 0);
            isi.add(judul, g);
            g.gridy = y++; g.insets = new Insets(0, 0, 14, 0);
            isi.add(sub, g);
        }

        void field(String label, JComponent input) {
            g.gridy = y++; g.insets = new Insets(0, 0, 6, 0);
            isi.add(labelField(label), g);
            baris(input, 12);
        }

        void baris(JComponent c, int bawah) {
            g.gridy = y++; g.insets = new Insets(0, 0, bawah, 0);
            isi.add(c, g);
        }

        void dua(String l1, JComponent c1, String l2, JComponent c2) {
            g.gridwidth = 1;
            g.gridy = y; g.gridx = 0; g.weightx = 0.6; g.insets = new Insets(0, 0, 6, 10);
            isi.add(labelField(l1), g);
            g.gridx = 1; g.weightx = 0.4; g.insets = new Insets(0, 0, 6, 0);
            isi.add(labelField(l2), g);
            g.gridy = y + 1; g.gridx = 0; g.weightx = 0.6; g.insets = new Insets(0, 0, 6, 10);
            isi.add(c1, g);
            g.gridx = 1; g.weightx = 0.4; g.insets = new Insets(0, 0, 6, 0);
            isi.add(c2, g);
            g.gridx = 0; g.gridwidth = 2; g.weightx = 1;
            y += 2;
        }

        private static JLabel labelField(String teks) {
            return Tema.label(teks, Font.BOLD, 12, new Color(55, 65, 81));
        }

        /** Bungkus isi form + ringkasan + tombol menjadi kartu (bagian bawah selalu terlihat). */
        JComponent kartu(JPanel ringkasan, JPanel aksi) {
            g.gridy = y; g.weighty = 1;
            isi.add(Box.createVerticalGlue(), g);

            PanelBulat kartu = new PanelBulat(18, Tema.KARTU, Tema.GARIS);
            kartu.setLayout(new BorderLayout());
            JScrollPane sp = new JScrollPane(isi);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            Tema.gayaScroll(sp);
            sp.getViewport().setOpaque(false);
            kartu.add(sp, BorderLayout.CENTER);

            JPanel footer = new JPanel(new BorderLayout(0, 12));
            footer.setOpaque(false);
            footer.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, Tema.GARIS),
                    new EmptyBorder(14, 22, 18, 22)));
            footer.add(ringkasan, BorderLayout.CENTER);
            aksi.setOpaque(false);
            footer.add(aksi, BorderLayout.SOUTH);
            kartu.add(footer, BorderLayout.SOUTH);
            kartu.setPreferredSize(new Dimension(380, 0));
            return kartu;
        }
    }

    // =====================================================================
    //   KOMPONEN TAMPILAN (nested class) - semua ada di file ini
    // =====================================================================

    /** Satu baris rekap kategori di dashboard: nama, berat, poin, dan bar persentase. */
    static class BarisRekap extends JPanel {
        BarisRekap(String nama, Color warna, double berat, int poin, double persen) {
            super(new BorderLayout(0, 8));
            setOpaque(false);
            JPanel atas = new JPanel(new BorderLayout());
            atas.setOpaque(false);
            JLabel lNama = Tema.label("  " + nama, Font.BOLD, 14, Tema.TEKS);
            lNama.setIcon(new Icon() {
                @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(warna);
                    g2.fillRoundRect(x, y, 12, 12, 4, 4);
                    g2.dispose();
                }
                @Override public int getIconWidth() { return 12; }
                @Override public int getIconHeight() { return 12; }
            });
            atas.add(lNama, BorderLayout.WEST);
            atas.add(Tema.label(Format.kg(berat) + "   •   " + Format.poin(poin), Font.BOLD, 13, Tema.TEKS_SAMAR),
                    BorderLayout.EAST);
            add(atas, BorderLayout.NORTH);

            JComponent bar = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int h = 10;
                    g2.setColor(new Color(243, 244, 246));
                    g2.fillRoundRect(0, 0, getWidth(), h, h, h);
                    g2.setColor(warna);
                    int w = (int) Math.round(getWidth() * persen);
                    if (w > 0) g2.fillRoundRect(0, 0, Math.max(w, h), h, h, h);
                    g2.dispose();
                }
            };
            bar.setPreferredSize(new Dimension(0, 10));
            add(bar, BorderLayout.CENTER);
            add(Tema.label(Math.round(persen * 100) + "% dari total berat sampah", Font.PLAIN, 11, Tema.TEKS_PUDAR),
                    BorderLayout.SOUTH);
        }
    }

    /** Satu baris aktivitas terbaru di dashboard. */
    static class BarisAktivitas extends JPanel {
        BarisAktivitas(Transaksi t) {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(243, 244, 246)),
                    new EmptyBorder(9, 0, 9, 0)));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            boolean masuk = t.getPerubahanPoin() >= 0;
            JComponent bulat = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color c = masuk ? Tema.SUKSES : Tema.BAHAYA;
                    int y0 = (getHeight() - 34) / 2;
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 30));
                    g2.fillOval(0, y0, 34, 34);
                    g2.setColor(c);
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    // panah: turun (setor masuk) / naik (tukar keluar)
                    if (masuk) {
                        g2.drawLine(17, y0 + 10, 17, y0 + 24);
                        g2.drawLine(11, y0 + 18, 17, y0 + 24);
                        g2.drawLine(23, y0 + 18, 17, y0 + 24);
                    } else {
                        g2.drawLine(17, y0 + 10, 17, y0 + 24);
                        g2.drawLine(11, y0 + 16, 17, y0 + 10);
                        g2.drawLine(23, y0 + 16, 17, y0 + 10);
                    }
                    g2.dispose();
                }
            };
            bulat.setPreferredSize(new Dimension(34, 34));
            add(bulat, BorderLayout.WEST);

            JPanel teks = new JPanel(new GridLayout(2, 1, 0, 1));
            teks.setOpaque(false);
            teks.add(Tema.label(t.getNamaNasabah() + "  •  " + t.getJenisTransaksi(), Font.BOLD, 13, Tema.TEKS));
            teks.add(Tema.label(t.getKeterangan() + "  •  " + Format.tanggal(t.getTanggal()),
                    Font.PLAIN, 12, Tema.TEKS_SAMAR));
            add(teks, BorderLayout.CENTER);

            add(Tema.label((masuk ? "+" : "") + Format.angka(t.getPerubahanPoin()), Font.BOLD, 14,
                    masuk ? Tema.PRIMER_GELAP : Tema.BAHAYA), BorderLayout.EAST);
        }
    }

    /** Tombol menu sidebar dengan ikon kecil yang digambar sendiri. */
    static class TombolMenu extends JToggleButton {
        enum Ikon { DASHBOARD, SETOR, NASABAH, TUKAR }

        private final Ikon ikon;

        TombolMenu(String teks, Ikon ikon) {
            super(teks);
            this.ikon = ikon;
            setFont(Tema.font(Font.BOLD, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(11, 44, 11, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(52, 211, 153));
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            Color warna = isSelected() ? Color.WHITE : Tema.SIDEBAR_TERANG;
            setForeground(warna);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = 16;
            int cy = getHeight() / 2;
            switch (ikon) {
                case DASHBOARD:
                    g2.drawRoundRect(x, cy - 8, 7, 7, 2, 2);
                    g2.drawRoundRect(x + 10, cy - 8, 7, 7, 2, 2);
                    g2.drawRoundRect(x, cy + 2, 7, 7, 2, 2);
                    g2.drawRoundRect(x + 10, cy + 2, 7, 7, 2, 2);
                    break;
                case SETOR:
                    g2.drawLine(x, cy - 5, x + 17, cy - 5);
                    g2.drawLine(x + 6, cy - 8, x + 11, cy - 8);
                    g2.drawRoundRect(x + 2, cy - 5, 13, 14, 3, 3);
                    break;
                case NASABAH:
                    g2.drawOval(x + 5, cy - 9, 8, 8);
                    g2.drawArc(x + 1, cy + 1, 16, 14, 0, 180);
                    break;
                default:
                    g2.drawLine(x, cy - 4, x + 16, cy - 4);
                    g2.drawLine(x + 12, cy - 8, x + 16, cy - 4);
                    g2.drawLine(x + 1, cy + 5, x + 17, cy + 5);
                    g2.drawLine(x + 1, cy + 5, x + 5, cy + 9);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Dialog mutasi poin satu nasabah.
     * LinkedList riwayat (terbaru di depan) ditelusuri mundur dengan descendingIterator()
     * untuk menghitung saldo berjalan, lalu disimpan di HashMap kode -> saldo.
     */
    static class MutasiDialog extends JDialog {
        MutasiDialog(Frame owner, Nasabah n, LinkedList<Transaksi> riwayat) {
            super(owner, "Mutasi Poin", true);

            HashMap<String, Integer> saldoSetelah = new HashMap<>();
            int berjalan = 0;
            Iterator<Transaksi> mundur = riwayat.descendingIterator();   // dari transaksi paling lama
            while (mundur.hasNext()) {
                Transaksi t = mundur.next();
                berjalan += t.getPerubahanPoin();
                saldoSetelah.put(t.getKode(), berjalan);
            }

            DefaultTableModel m = modelTabel("Tanggal", "Transaksi", "Jenis", "Poin", "Saldo Poin");
            for (Transaksi t : riwayat) {
                int p = t.getPerubahanPoin();
                m.addRow(new Object[]{
                    Format.tanggal(t.getTanggal()), t.getKode() + "\n" + t.getKeterangan(), t.getJenisTransaksi(),
                    (p >= 0 ? "+" : "") + Format.angka(p), Format.angka(saldoSetelah.get(t.getKode()))
                });
            }
            JTable tabel = new JTable(m);
            tabel.setRowHeight(50);
            tabel.setShowVerticalLines(false);
            tabel.setGridColor(new Color(243, 244, 246));
            tabel.setIntercellSpacing(new Dimension(0, 1));
            tabel.setFillsViewportHeight(true);
            tabel.getTableHeader().setDefaultRenderer(new RendererTabel.Header());
            tabel.getTableHeader().setPreferredSize(new Dimension(0, 38));
            tabel.setDefaultRenderer(Object.class, new RendererTabel.Teks(false, Tema.TEKS_SAMAR, SwingConstants.LEFT));
            tabel.getColumnModel().getColumn(1).setCellRenderer(new RendererTabel.DuaBaris(Tema.TEKS_SAMAR));
            tabel.getColumnModel().getColumn(2).setCellRenderer(new RendererTabel.Pil());
            tabel.getColumnModel().getColumn(3).setCellRenderer(new RendererTabel.Teks(true, Tema.TEKS, SwingConstants.RIGHT));
            tabel.getColumnModel().getColumn(4).setCellRenderer(new RendererTabel.Teks(true, Tema.PRIMER_GELAP, SwingConstants.RIGHT));
            int[] lebar = {140, 210, 110, 90, 100};
            for (int i = 0; i < lebar.length; i++) tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);

            JPanel isi = new JPanel(new BorderLayout(0, 14));
            isi.setBackground(Tema.KARTU);
            isi.setBorder(new EmptyBorder(20, 22, 18, 22));
            JPanel kepala = new JPanel(new BorderLayout());
            kepala.setOpaque(false);
            JPanel judul = new JPanel(new GridLayout(2, 1, 0, 3));
            judul.setOpaque(false);
            judul.add(Tema.label("Mutasi Poin  •  " + n.getNama(), Font.BOLD, 17, Tema.TEKS));
            judul.add(Tema.label(n.getKode() + "  •  " + riwayat.size() + " transaksi  •  total setoran "
                    + Format.kg(n.getTotalBeratKg()), Font.PLAIN, 12, Tema.TEKS_SAMAR));
            kepala.add(judul, BorderLayout.WEST);
            PanelBulat saldo = new PanelBulat(14, Tema.PRIMER_MUDA);
            saldo.setLayout(new GridLayout(2, 1));
            saldo.setBorder(new EmptyBorder(8, 16, 8, 16));
            saldo.add(Tema.label("SALDO AKHIR", Font.BOLD, 10, Tema.TEKS_SAMAR));
            saldo.add(Tema.label(Format.poin(n.getSaldoPoin()), Font.BOLD, 16, Tema.PRIMER_GELAP));
            kepala.add(saldo, BorderLayout.EAST);
            isi.add(kepala, BorderLayout.NORTH);

            JScrollPane sp = new JScrollPane(tabel);
            Tema.gayaScroll(sp);
            sp.setBorder(new Tema.BorderBulat(Tema.GARIS, 12, 1));
            sp.setPreferredSize(new Dimension(680, 330));
            isi.add(sp, BorderLayout.CENTER);

            TombolModern tutup = new TombolModern("Tutup", TombolModern.Gaya.GARIS);
            tutup.addActionListener(e -> dispose());
            JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            bawah.setOpaque(false);
            bawah.add(tutup);
            isi.add(bawah, BorderLayout.SOUTH);

            setContentPane(isi);
            pack();
            setLocationRelativeTo(owner);
        }
    }

    public static final class Tema {

        // ---------------- Palet warna ----------------
        public static final Color PRIMER = new Color(5, 150, 105);
        public static final Color PRIMER_GELAP = new Color(4, 120, 87);
        public static final Color PRIMER_MUDA = new Color(236, 253, 245);
        public static final Color LATAR = new Color(243, 246, 244);
        public static final Color SIDEBAR = new Color(6, 78, 59);
        public static final Color SIDEBAR_TERANG = new Color(167, 243, 208);
        public static final Color UNGU = new Color(139, 92, 246);
        public static final Color KARTU = Color.WHITE;
        public static final Color GARIS = new Color(229, 231, 235);
        public static final Color TEKS = new Color(17, 24, 39);
        public static final Color TEKS_SAMAR = new Color(107, 114, 128);
        public static final Color TEKS_PUDAR = new Color(156, 163, 175);
        public static final Color ZEBRA = new Color(249, 250, 251);

        public static final Color SUKSES = new Color(16, 185, 129);
        public static final Color SUKSES_GELAP = new Color(5, 150, 105);
        public static final Color BAHAYA = new Color(220, 38, 38);
        public static final Color BAHAYA_MUDA = new Color(254, 226, 226);
        public static final Color PERINGATAN = new Color(245, 158, 11);
        public static final Color INFO = new Color(59, 130, 246);

        // warna badge [latar, teks]
        public static final Color[] BADGE_PLASTIK = {new Color(219, 234, 254), new Color(29, 78, 216)};
        public static final Color[] BADGE_KERTAS = {new Color(254, 243, 199), new Color(180, 83, 9)};
        public static final Color[] BADGE_LOGAM = {new Color(237, 233, 254), new Color(109, 40, 217)};
        public static final Color[] BADGE_SETOR = {new Color(209, 250, 229), new Color(4, 120, 87)};
        public static final Color[] BADGE_TUKAR = {new Color(254, 226, 226), new Color(185, 28, 28)};
        public static final Color[] BADGE_TUNAI = {new Color(209, 250, 229), new Color(4, 120, 87)};
        public static final Color[] BADGE_SEMBAKO = {new Color(254, 243, 199), new Color(180, 83, 9)};
        public static final Color[] BADGE_PULSA = {new Color(219, 234, 254), new Color(29, 78, 216)};

        /** Warna aksen utama per kategori sampah. */
        public static Color warnaKategori(String kode) {
            switch (kode) {
                case "PLASTIK": return INFO;
                case "KERTAS": return PERINGATAN;
                default: return UNGU;
            }
        }

        public static final String FONT = pilihFont();

        private Tema() {
        }

        private static String pilihFont() {
            // HASHSET berisi nama font yang terpasang di komputer
            HashSet<String> ada = new HashSet<>();
            for (String nama : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
                ada.add(nama);
            }
            for (String f : new String[]{"Segoe UI", "Inter", "Roboto", "Noto Sans", "DejaVu Sans"}) {
                if (ada.contains(f)) return f;
            }
            return Font.SANS_SERIF;
        }

        public static Font font(int style, float ukuran) {
            return new Font(FONT, style, Math.round(ukuran));
        }

        /** Pasang Look & Feel dasar + font & warna default. Panggil sebelum membuat jendela. */
        public static void pasang() {
            try {
                MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
                UIManager.put("swing.boldMetal", Boolean.FALSE);
                UIManager.setLookAndFeel(new MetalLookAndFeel());
            } catch (Exception ignored) {
                // tetap jalan dengan L&F bawaan
            }
            Font biasa = font(Font.PLAIN, 13);
            for (String k : new String[]{"Label.font", "Button.font", "ToggleButton.font", "TextField.font",
                "TextArea.font", "ComboBox.font", "Spinner.font", "FormattedTextField.font", "Table.font",
                "List.font", "CheckBox.font", "OptionPane.messageFont", "OptionPane.buttonFont", "ToolTip.font"}) {
                UIManager.put(k, biasa);
            }
            UIManager.put("TableHeader.font", font(Font.BOLD, 12));
            UIManager.put("Panel.background", KARTU);
            UIManager.put("OptionPane.background", KARTU);
            UIManager.put("Label.foreground", TEKS);
            UIManager.put("Button.disabledText", TEKS_PUDAR);
            UIManager.put("ComboBox.selectionBackground", PRIMER_MUDA);
            UIManager.put("ComboBox.selectionForeground", TEKS);
            UIManager.put("List.selectionBackground", PRIMER_MUDA);
            UIManager.put("List.selectionForeground", TEKS);
            UIManager.put("TextField.selectionBackground", new Color(167, 243, 208));
            UIManager.put("TextArea.selectionBackground", new Color(167, 243, 208));
            UIManager.put("ToolTip.background", TEKS);
            UIManager.put("ToolTip.foreground", Color.WHITE);
        }

        // =========================================================
        //                    Border & gaya input
        // =========================================================

        /** Border garis dengan sudut membulat. */
        public static class BorderBulat extends AbstractBorder {
            private final Color warna;
            private final int radius;
            private final int tebal;

            public BorderBulat(Color warna, int radius, int tebal) {
                this.warna = warna;
                this.radius = radius;
                this.tebal = tebal;
            }

            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(tebal));
                g2.drawRoundRect(x + tebal / 2, y + tebal / 2, w - tebal, h - tebal, radius, radius);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(tebal + 1, tebal + 1, tebal + 1, tebal + 1);
            }
        }

        public static Border borderInput(boolean fokus) {
            return new CompoundBorder(
                    new BorderBulat(fokus ? PRIMER : GARIS, 12, fokus ? 2 : 1),
                    new EmptyBorder(fokus ? 7 : 8, fokus ? 11 : 12, fokus ? 7 : 8, fokus ? 11 : 12));
        }

        /** Field teks: border membulat yang berubah warna saat fokus. */
        public static void gayaInput(JComponent c) {
            c.setFont(font(Font.PLAIN, 13));
            c.setForeground(TEKS);
            c.setBackground(KARTU);
            c.setBorder(borderInput(false));
            c.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { c.setBorder(borderInput(true)); }
                @Override public void focusLost(FocusEvent e) { c.setBorder(borderInput(false)); }
            });
        }

        public static void gayaCombo(JComboBox<?> cb) {
            cb.setUI(new BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    return new TombolPanah(false);
                }

                @Override
                public void paintCurrentValueBackground(Graphics g, Rectangle b, boolean hasFocus) {
                    g.setColor(KARTU);
                    g.fillRect(b.x, b.y, b.width, b.height);
                }

                @Override
                public void paintCurrentValue(Graphics g, Rectangle b, boolean hasFocus) {
                    super.paintCurrentValue(g, b, false);
                }
            });
            cb.setFont(font(Font.PLAIN, 13));
            cb.setBackground(KARTU);
            cb.setForeground(TEKS);
            cb.setBorder(new CompoundBorder(new BorderBulat(GARIS, 12, 1), new EmptyBorder(4, 8, 4, 4)));
            cb.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                    JLabel lb = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
                    lb.setBorder(new EmptyBorder(6, 8, 6, 8));
                    return lb;
                }
            });
            cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public static void gayaSpinner(JSpinner sp) {
            sp.setUI(new BasicSpinnerUI() {
                @Override
                protected Component createNextButton() {
                    JButton b = new TombolPanah(true);
                    installNextButtonListeners(b);
                    return b;
                }

                @Override
                protected Component createPreviousButton() {
                    JButton b = new TombolPanah(false);
                    installPreviousButtonListeners(b);
                    return b;
                }
            });
            sp.setBorder(new CompoundBorder(new BorderBulat(GARIS, 12, 1), new EmptyBorder(3, 4, 3, 4)));
            sp.setBackground(KARTU);
            JComponent ed = sp.getEditor();
            if (ed instanceof JSpinner.DefaultEditor) {
                JFormattedTextField tf = ((JSpinner.DefaultEditor) ed).getTextField();
                tf.setBorder(new EmptyBorder(4, 8, 4, 4));
                tf.setFont(font(Font.PLAIN, 13));
                tf.setHorizontalAlignment(JTextField.LEFT);
                tf.setBackground(KARTU);
            }
        }

        /** Scrollbar tipis dengan thumb membulat. */
        public static void gayaScroll(JScrollPane sp) {
            sp.setBorder(BorderFactory.createEmptyBorder());
            sp.getViewport().setBackground(KARTU);
            for (JScrollBar sb : new JScrollBar[]{sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
                sb.setUI(new BasicScrollBarUI() {
                    @Override
                    protected void configureScrollBarColors() {
                        thumbColor = new Color(209, 213, 219);
                        trackColor = KARTU;
                    }

                    @Override protected JButton createDecreaseButton(int o) { return tombolKosong(); }
                    @Override protected JButton createIncreaseButton(int o) { return tombolKosong(); }

                    @Override
                    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                        g.setColor(KARTU);
                        g.fillRect(r.x, r.y, r.width, r.height);
                    }

                    @Override
                    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                        if (r.isEmpty()) return;
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(isThumbRollover() ? TEKS_PUDAR : thumbColor);
                        g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                        g2.dispose();
                    }
                });
                sb.setPreferredSize(sb.getOrientation() == JScrollBar.VERTICAL
                        ? new Dimension(10, 0) : new Dimension(0, 10));
                sb.setUnitIncrement(16);
            }
        }

        private static JButton tombolKosong() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        public static JLabel label(String teks, int style, float ukuran, Color warna) {
            JLabel l = new JLabel(teks);
            l.setFont(font(style, ukuran));
            l.setForeground(warna);
            return l;
        }

        // =========================================================
        //        Tombol panah kecil untuk combo & spinner
        // =========================================================

        static class TombolPanah extends JButton {
            private final boolean atas;

            TombolPanah(boolean atas) {
                this.atas = atas;
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setFocusable(false);
                setOpaque(false);
                setPreferredSize(new Dimension(24, 12));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? PRIMER : TEKS_SAMAR);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int s = Math.min(4, Math.max(2, getHeight() / 4));
                if (atas) {
                    g2.drawLine(cx - s, cy + s / 2, cx, cy - s / 2);
                    g2.drawLine(cx, cy - s / 2, cx + s, cy + s / 2);
                } else {
                    g2.drawLine(cx - s, cy - s / 2, cx, cy + s / 2);
                    g2.drawLine(cx, cy + s / 2, cx + s, cy - s / 2);
                }
                g2.dispose();
            }
        }
    }

    /** Panel dengan sudut membulat dan garis tepi tipis (dipakai sebagai "kartu"). */
    static class PanelBulat extends JPanel {

        private final int radius;
        private Color warnaGaris;

        public PanelBulat(int radius, Color latar, Color warnaGaris) {
            this.radius = radius;
            this.warnaGaris = warnaGaris;
            setBackground(latar);
            setOpaque(false);
        }

        public PanelBulat(int radius, Color latar) {
            this(radius, latar, null);
        }

        public void setWarnaGaris(Color warnaGaris) {
            this.warnaGaris = warnaGaris;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (warnaGaris != null) {
                g2.setColor(warnaGaris);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Tombol flat dengan sudut membulat dan efek hover. */
    static class TombolModern extends JButton {

        public enum Gaya { PRIMER, SUKSES, BAHAYA, GARIS }

        private Color isi;
        private Color hover;
        private Color garis;

        public TombolModern(String teks, Gaya gaya) {
            super(teks);
            setGaya(gaya);
            setFont(Tema.font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public final void setGaya(Gaya gaya) {
            garis = null;
            switch (gaya) {
                case PRIMER:
                    isi = Tema.PRIMER; hover = Tema.PRIMER_GELAP; setForeground(Color.WHITE); break;
                case SUKSES:
                    isi = Tema.SUKSES; hover = Tema.SUKSES_GELAP; setForeground(Color.WHITE); break;
                case BAHAYA:
                    isi = Tema.BAHAYA_MUDA; hover = new Color(254, 202, 202); setForeground(Tema.BAHAYA); break;
                default:
                    isi = Tema.KARTU; hover = Tema.ZEBRA; garis = Tema.GARIS; setForeground(Tema.TEKS);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color warna;
            if (!isEnabled()) {
                warna = new Color(243, 244, 246);
            } else if (getModel().isPressed()) {
                warna = hover.darker();
            } else if (getModel().isRollover()) {
                warna = hover;
            } else {
                warna = isi;
            }
            g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (garis != null && isEnabled()) {
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Satu pilihan pada segmented control (mis. "Kiloan" | "Satuan"). */
    static class TombolSegmen extends JToggleButton {

        public TombolSegmen(String teks) {
            super(teks);
            setFont(Tema.font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(Tema.PRIMER);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                setForeground(Color.WHITE);
            } else {
                setForeground(getModel().isRollover() ? Tema.PRIMER : Tema.TEKS_SAMAR);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Toggle switch bergaya iOS/Android (pengganti JCheckBox). */
    static class Sakelar extends JToggleButton {

        public Sakelar() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(44, 24);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = 44;
            int h = 24;
            int y = (getHeight() - h) / 2;
            g2.setColor(isSelected() ? Tema.PRIMER : new Color(209, 213, 219));
            g2.fillRoundRect(0, y, w, h, h, h);
            int knob = h - 6;
            int kx = isSelected() ? w - knob - 3 : 3;
            g2.setColor(Color.WHITE);
            g2.fillOval(kx, y + 3, knob, knob);
            g2.dispose();
        }
    }

    /** JTextField dengan teks placeholder dan (opsional) ikon kaca pembesar untuk pencarian. */
    static class FieldTeks extends JTextField {

        private final String placeholder;
        private final boolean ikonCari;

        public FieldTeks(String placeholder, boolean ikonCari) {
            this.placeholder = placeholder;
            this.ikonCari = ikonCari;
            Tema.gayaInput(this);
            if (ikonCari) {
                setBorderCari(false);
                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { setBorderCari(true); }
                    @Override public void focusLost(FocusEvent e) { setBorderCari(false); }
                });
            }
        }

        private void setBorderCari(boolean fokus) {
            // ruang kiri ekstra untuk ikon
            setBorder(new CompoundBorder(Tema.borderInput(fokus), new EmptyBorder(0, 22, 0, 0)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (ikonCari) {
                g2.setColor(Tema.TEKS_PUDAR);
                g2.setStroke(new BasicStroke(1.8f));
                int cy = getHeight() / 2;
                g2.drawOval(13, cy - 7, 11, 11);
                g2.drawLine(22, cy + 3, 26, cy + 7);
            }
            if (getText().isEmpty() && placeholder != null) {
                Insets in = getInsets();
                g2.setColor(Tema.TEKS_PUDAR);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(placeholder, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    /** Label berbentuk pil berwarna, mis. untuk status "Cuci", "Setrika", "Selesai". */
    static class Badge extends JComponent {

        private String teks = "";
        private Color latar = Tema.PRIMER_MUDA;
        private Color warnaTeks = Tema.PRIMER;

        public Badge() {
            setFont(Tema.font(Font.BOLD, 12));
        }

        public void set(String teks, Color[] warna) {
            this.teks = teks;
            this.latar = warna[0];
            this.warnaTeks = warna[1];
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(teks) + 26, fm.getHeight() + 8);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Dimension d = getPreferredSize();
            int x = 0;
            int y = (getHeight() - d.height) / 2;
            g2.setColor(latar);
            g2.fillRoundRect(x, y, d.width, d.height, d.height, d.height);
            // titik kecil di kiri
            g2.setColor(warnaTeks);
            int dot = 6;
            g2.fillOval(x + 9, y + (d.height - dot) / 2, dot, dot);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, x + 19, y + (d.height - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Kartu ringkasan angka di bagian atas dashboard. */
    static class KartuStatistik extends PanelBulat {

        public enum Ikon { NASABAH, SAMPAH, POIN, TUKAR }

        private final JLabel lblNilai;

        public KartuStatistik(String judul, Ikon ikon, Color aksen) {
            super(16, Tema.KARTU, Tema.GARIS);
            setLayout(new BorderLayout(14, 0));
            setBorder(new EmptyBorder(13, 18, 13, 18));

            add(new KotakIkon(ikon, aksen), BorderLayout.WEST);

            JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
            teks.setOpaque(false);
            teks.add(Tema.label(judul, Font.PLAIN, 13, Tema.TEKS_SAMAR));
            lblNilai = Tema.label("0", Font.BOLD, 22, Tema.TEKS);
            teks.add(lblNilai);
            add(teks, BorderLayout.CENTER);
        }

        public void setNilai(String nilai) {
            lblNilai.setText(nilai);
        }

        /** Kotak ikon kecil yang digambar dengan Java2D (tanpa file gambar). */
        private static class KotakIkon extends JComponent {
            private final Ikon ikon;
            private final Color aksen;

            KotakIkon(Ikon ikon, Color aksen) {
                this.ikon = ikon;
                this.aksen = aksen;
                setPreferredSize(new Dimension(46, 46));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int s = 46;
                int y0 = (getHeight() - s) / 2;
                g2.setColor(new Color(aksen.getRed(), aksen.getGreen(), aksen.getBlue(), 32));
                g2.fillRoundRect(0, y0, s, s, 14, 14);
                g2.setColor(aksen);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = s / 2;
                int cy = y0 + s / 2;
                switch (ikon) {
                    case NASABAH: // orang
                        g2.drawOval(cx - 5, cy - 11, 10, 10);
                        g2.drawArc(cx - 10, cy + 1, 20, 18, 0, 180);
                        break;
                    case SAMPAH: // tempat sampah
                        g2.drawLine(cx - 11, cy - 7, cx + 11, cy - 7);
                        g2.drawLine(cx - 3, cy - 11, cx + 3, cy - 11);
                        g2.drawRoundRect(cx - 8, cy - 7, 16, 18, 4, 4);
                        g2.drawLine(cx - 3, cy - 2, cx - 3, cy + 6);
                        g2.drawLine(cx + 3, cy - 2, cx + 3, cy + 6);
                        break;
                    case POIN: // koin bintang
                        g2.drawOval(cx - 11, cy - 11, 22, 22);
                        g2.setFont(Tema.font(Font.BOLD, 13));
                        FontMetrics fmp = g2.getFontMetrics();
                        g2.drawString("P", cx - fmp.stringWidth("P") / 2, cy + fmp.getAscent() / 2 - 2);
                        break;
                    default: // Rp
                        g2.setFont(Tema.font(Font.BOLD, 15));
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString("Rp", cx - fm.stringWidth("Rp") / 2, cy + fm.getAscent() / 2 - 2);
                }
                g2.dispose();
            }
        }
    }

    /** Kumpulan renderer untuk membuat JTable terlihat modern. */
    static final class RendererTabel {

        private RendererTabel() {
        }

        private static Color warnaBaris(JTable t, int row, boolean sel) {
            if (sel) return Tema.PRIMER_MUDA;
            return row % 2 == 0 ? Tema.KARTU : Tema.ZEBRA;
        }

        /** Renderer teks biasa: baris zebra, padding, sel terpilih ungu muda. */
        public static class Teks extends DefaultTableCellRenderer {
            private final boolean tebal;
            private final Color warna;
            private final int rata;

            public Teks(boolean tebal, Color warna, int rata) {
                this.tebal = tebal;
                this.warna = warna;
                this.rata = rata;
            }

            public Teks() {
                this(false, Tema.TEKS, LEFT);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setBackground(warnaBaris(t, row, sel));
                setForeground(warna);
                setFont(Tema.font(tebal ? Font.BOLD : Font.PLAIN, 13));
                setHorizontalAlignment(rata);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return this;
            }
        }

        /** Renderer badge: status (Cuci/Setrika/Selesai) dan jenis layanan (Kiloan/Satuan). */
        public static class Pil implements TableCellRenderer {
            private final JPanel wadah = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            private final Badge badge = new Badge();

            public Pil() {
                wadah.add(badge);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                wadah.setBackground(warnaBaris(t, row, sel));
                String s = String.valueOf(v);
                badge.set(s, warnaUntuk(v));
                int tinggi = t.getRowHeight();
                Dimension d = badge.getPreferredSize();
                ((FlowLayout) wadah.getLayout()).setVgap(Math.max(0, (tinggi - d.height) / 2));
                return wadah;
            }
        }

        /**
         * Renderer dua baris: baris pertama tebal, baris kedua kecil berwarna.
         * Nilai sel dipisah dengan "\n", mis. "Budi Santoso\n0812...".
         */
        public static class DuaBaris implements TableCellRenderer {
            private final JPanel wadah = new JPanel(new GridBagLayout());
            private final JLabel atas = new JLabel();
            private final JLabel bawah = new JLabel();

            public DuaBaris(Color warnaBawah) {
                atas.setFont(Tema.font(Font.BOLD, 13));
                atas.setForeground(Tema.TEKS);
                bawah.setFont(Tema.font(Font.PLAIN, 12));
                bawah.setForeground(warnaBawah);
                GridBagConstraints g = new GridBagConstraints();
                g.gridx = 0; g.weightx = 1; g.anchor = GridBagConstraints.WEST;
                g.insets = new Insets(0, 14, 0, 14);
                g.gridy = 0;
                wadah.add(atas, g);
                g.gridy = 1;
                wadah.add(bawah, g);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                String[] bagian = String.valueOf(v).split("\n", 2);
                atas.setText(bagian[0]);
                bawah.setText(bagian.length > 1 ? bagian[1] : "");
                bawah.setVisible(bagian.length > 1);
                wadah.setBackground(warnaBaris(t, row, sel));
                return wadah;
            }
        }

        public static Color[] warnaUntuk(Object v) {
            switch (String.valueOf(v)) {
                case "Plastik": return Tema.BADGE_PLASTIK;
                case "Kertas": return Tema.BADGE_KERTAS;
                case "Logam": return Tema.BADGE_LOGAM;
                case "Setoran": return Tema.BADGE_SETOR;
                case "Penukaran": return Tema.BADGE_TUKAR;
                case "Sembako": return Tema.BADGE_SEMBAKO;
                case "Pulsa": return Tema.BADGE_PULSA;
                default: return Tema.BADGE_TUNAI;
            }
        }

        /** Header tabel: latar abu terang, huruf kapital kecil. */
        public static class Header extends DefaultTableCellRenderer {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(),
                        false, false, row, col);
                setBackground(Tema.ZEBRA);
                setForeground(Tema.TEKS_SAMAR);
                setFont(Tema.font(Font.BOLD, 11));
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, Tema.GARIS),
                        new EmptyBorder(0, 14, 0, 14)));
                String h = String.valueOf(v);
                setHorizontalAlignment(h.contains("Poin") || h.contains("Nilai") || h.contains("Berat") ? RIGHT : LEFT);
                return this;
            }
        }
    }

    /** Notifikasi kecil yang muncul sebentar di bawah jendela, lalu hilang sendiri. */
    static final class Toast {

        private Toast() {
        }

        public static void tampil(JFrame frame, String pesan, boolean sukses) {
            JLayeredPane lp = frame.getLayeredPane();

            PanelBulat p = new PanelBulat(14, Tema.TEKS);
            p.setLayout(new BorderLayout(10, 0));
            p.setBorder(new EmptyBorder(12, 16, 12, 20));

            JComponent titik = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(sukses ? Tema.SUKSES : Tema.PERINGATAN);
                    g2.fillOval(0, (getHeight() - 10) / 2, 10, 10);
                    g2.dispose();
                }
            };
            titik.setPreferredSize(new Dimension(10, 10));
            p.add(titik, BorderLayout.WEST);
            p.add(Tema.label(pesan, Font.BOLD, 13, Color.WHITE), BorderLayout.CENTER);

            Dimension d = p.getPreferredSize();
            p.setBounds((lp.getWidth() - d.width) / 2, lp.getHeight() - d.height - 36, d.width, d.height);
            lp.add(p, JLayeredPane.POPUP_LAYER);
            lp.revalidate();
            lp.repaint();

            Timer t = new Timer(2600, e -> {
                lp.remove(p);
                lp.repaint();
            });
            t.setRepeats(false);
            t.start();
        }
    }
}
