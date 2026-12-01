package banksampah.view;

import banksampah.dao.AdminDAO;
import banksampah.model.Admin;
import banksampah.view.MainFrame.FieldTeks;
import banksampah.view.MainFrame.PanelBulat;
import banksampah.view.MainFrame.Tema;
import banksampah.view.MainFrame.TombolModern;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.SQLException;

/**
 * Halaman login admin. Setelah username & password benar, dashboard (MainFrame) dibuka.
 * Gagal 5 kali berturut-turut -> tombol masuk dikunci 30 detik.
 */
public class LoginFrame extends JFrame {

    private static final int MAKS_GAGAL = 5;
    private static final int DETIK_KUNCI = 30;

    private final AdminDAO adminDAO = new AdminDAO();

    private final FieldTeks txtUser = new FieldTeks("Masukkan username", false);
    private final JPasswordField txtPass = new JPasswordField();
    private final JCheckBox cbLihat = new JCheckBox("Tampilkan password");
    private final JLabel lblError = Tema.label(" ", Font.BOLD, 12, Tema.BAHAYA);
    private final TombolModern btnMasuk = new TombolModern("Masuk ke Dashboard", TombolModern.Gaya.PRIMER);

    private int gagal = 0;
    private Timer timerKunci;

    public LoginFrame() {
        super("Login Admin - BankSampahKu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buatIsi());
        setSize(920, 580);
        setResizable(false);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnMasuk);
        pasangEvent();
    }

    /** Dipakai Main & tombol logout untuk membuka halaman login. */
    public static void tampil() {
        new LoginFrame().setVisible(true);
    }

    // =========================================================
    //                        TAMPILAN
    // =========================================================

    private JPanel buatIsi() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buatPanelMerek());
        root.add(buatPanelForm());
        return root;
    }

    /** Sisi kiri: gradasi hijau + logo + keterangan singkat. */
    private JPanel buatPanelMerek() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(4, 120, 87), getWidth(), getHeight(), Tema.SIDEBAR));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // lingkaran dekoratif
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(-90, getHeight() - 230, 330, 330);
                g2.fillOval(getWidth() - 170, -110, 300, 300);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(40, 44, 40, 44));

        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(52, 211, 153), 52, 52, new Color(16, 185, 129)));
                g2.fillRoundRect(0, 0, 52, 52, 15, 15);
                g2.setColor(Tema.SIDEBAR);
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new java.awt.geom.QuadCurve2D.Double(13, 38, 14, 13, 38, 13));
                g2.draw(new java.awt.geom.QuadCurve2D.Double(13, 38, 38, 38, 38, 13));
                g2.drawLine(13, 38, 29, 22);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(52, 52));
        JPanel atas = new JPanel(new BorderLayout(14, 0));
        atas.setOpaque(false);
        atas.add(logo, BorderLayout.WEST);
        JPanel namaMerek = new JPanel(new GridLayout(2, 1));
        namaMerek.setOpaque(false);
        namaMerek.add(Tema.label("BankSampahKu", Font.BOLD, 22, Color.WHITE));
        namaMerek.add(Tema.label("Bank Sampah Digital & Daur Ulang", Font.PLAIN, 12, Tema.SIDEBAR_TERANG));
        atas.add(namaMerek, BorderLayout.CENTER);
        p.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel();
        tengah.setOpaque(false);
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.add(Box.createVerticalGlue());
        tengah.add(rata(Tema.label("Kelola bank sampah", Font.BOLD, 30, Color.WHITE)));
        tengah.add(rata(Tema.label("lebih rapi & transparan.", Font.BOLD, 30, Tema.SIDEBAR_TERANG)));
        tengah.add(Box.createVerticalStrut(18));
        for (String s : new String[]{"Catat setoran & hitung poin otomatis",
                                     "Pantau saldo dan mutasi tiap nasabah",
                                     "Proses penukaran poin + cetak struk"}) {
            tengah.add(rata(poin(s)));
            tengah.add(Box.createVerticalStrut(10));
        }
        tengah.add(Box.createVerticalGlue());
        p.add(tengah, BorderLayout.CENTER);

        p.add(Tema.label("© BankSampahKu  •  Panel khusus admin", Font.PLAIN, 11, new Color(110, 190, 160)),
                BorderLayout.SOUTH);
        return p;
    }

    private static JComponent rata(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static JPanel poin(String teks) {
        JComponent titik = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(52, 211, 153));
                g2.fillOval(0, 5, 10, 10);
                g2.setColor(Tema.SIDEBAR);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(2, 10, 4, 12);
                g2.drawLine(4, 12, 8, 7);
                g2.dispose();
            }
        };
        titik.setPreferredSize(new Dimension(12, 20));
        JPanel baris = new JPanel(new BorderLayout(10, 0));
        baris.setOpaque(false);
        baris.add(titik, BorderLayout.WEST);
        baris.add(Tema.label(teks, Font.PLAIN, 14, new Color(209, 250, 229)), BorderLayout.CENTER);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return baris;
    }

    /** Sisi kanan: formulir login. */
    private JPanel buatPanelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Tema.KARTU);

        JPanel f = new JPanel(new GridBagLayout());
        f.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        int y = 0;

        PanelBulat badge = new PanelBulat(20, Tema.PRIMER_MUDA);
        badge.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        badge.setBorder(new EmptyBorder(4, 12, 4, 12));
        badge.add(Tema.label("ADMIN", Font.BOLD, 11, Tema.PRIMER_GELAP));
        JPanel barisBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisBadge.setOpaque(false);
        barisBadge.add(badge);
        g.gridy = y++; g.insets = new Insets(0, 0, 12, 0);
        f.add(barisBadge, g);

        g.gridy = y++; g.insets = new Insets(0, 0, 4, 0);
        f.add(Tema.label("Selamat datang kembali", Font.BOLD, 24, Tema.TEKS), g);
        g.gridy = y++; g.insets = new Insets(0, 0, 26, 0);
        f.add(Tema.label("Masuk untuk mengelola setoran, nasabah, dan poin.",
                Font.PLAIN, 12, Tema.TEKS_SAMAR), g);

        g.gridy = y++; g.insets = new Insets(0, 0, 6, 0);
        f.add(Tema.label("Username", Font.BOLD, 12, new Color(55, 65, 81)), g);
        txtUser.setPreferredSize(new Dimension(0, 44));
        g.gridy = y++; g.insets = new Insets(0, 0, 14, 0);
        f.add(txtUser, g);

        g.gridy = y++; g.insets = new Insets(0, 0, 6, 0);
        f.add(Tema.label("Password", Font.BOLD, 12, new Color(55, 65, 81)), g);
        Tema.gayaInput(txtPass);
        txtPass.setPreferredSize(new Dimension(0, 44));
        txtPass.setCaretColor(Tema.TEKS);
        g.gridy = y++; g.insets = new Insets(0, 0, 8, 0);
        f.add(txtPass, g);

        cbLihat.setOpaque(false);
        cbLihat.setFont(Tema.font(Font.PLAIN, 12));
        cbLihat.setForeground(Tema.TEKS_SAMAR);
        cbLihat.setFocusPainted(false);
        cbLihat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        g.gridy = y++; g.insets = new Insets(0, 0, 6, 0);
        f.add(cbLihat, g);

        g.gridy = y++; g.insets = new Insets(0, 0, 10, 0);
        f.add(lblError, g);

        btnMasuk.setPreferredSize(new Dimension(0, 46));
        g.gridy = y++; g.insets = new Insets(0, 0, 0, 0);
        f.add(btnMasuk, g);

        f.setPreferredSize(new Dimension(360, 400));
        p.add(f);
        return p;
    }

    // =========================================================
    //                          EVENT
    // =========================================================

    private void pasangEvent() {
        btnMasuk.addActionListener(e -> prosesLogin());
        cbLihat.addActionListener(e -> txtPass.setEchoChar(cbLihat.isSelected() ? (char) 0 : '\u2022'));
        txtPass.setEchoChar('\u2022');
        // hapus pesan error begitu admin mulai mengetik ulang
        FocusAdapter bersihkan = new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { if (timerKunci == null) lblError.setText(" "); }
        };
        txtUser.addFocusListener(bersihkan);
        txtPass.addFocusListener(bersihkan);
        SwingUtilities.invokeLater(txtUser::requestFocusInWindow);
    }

    private void prosesLogin() {
        String user = txtUser.getText().trim();
        char[] pass = txtPass.getPassword();
        if (user.isEmpty() || pass.length == 0) {
            tampilError("Username dan password wajib diisi.");
            return;
        }
        final String password = new String(pass);
        java.util.Arrays.fill(pass, '\0');

        btnMasuk.setEnabled(false);
        btnMasuk.setText("Memeriksa...");
        new SwingWorker<Admin, Void>() {
            @Override
            protected Admin doInBackground() throws SQLException {
                return adminDAO.login(user, password);
            }

            @Override
            protected void done() {
                btnMasuk.setText("Masuk ke Dashboard");
                try {
                    Admin admin = get();
                    if (admin == null) {
                        gagal++;
                        txtPass.setText("");
                        if (gagal >= MAKS_GAGAL) {
                            kunciSementara();
                        } else {
                            btnMasuk.setEnabled(true);
                            tampilError("Username atau password salah. Sisa percobaan: " + (MAKS_GAGAL - gagal));
                            txtPass.requestFocusInWindow();
                        }
                        return;
                    }
                    dispose();
                    new MainFrame(admin).setVisible(true);
                } catch (Exception ex) {
                    btnMasuk.setEnabled(true);
                    Throwable sebab = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Tidak bisa memeriksa akun.\n\n" + sebab.getMessage()
                            + "\n\nPastikan MySQL berjalan dan database sudah di-import ulang\n"
                            + "(tabel admin ada di database/bank_sampah_db.sql).",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void tampilError(String pesan) {
        lblError.setText("<html>" + pesan + "</html>");
    }

    /** Kunci tombol masuk selama DETIK_KUNCI detik setelah terlalu banyak salah. */
    private void kunciSementara() {
        final int[] sisa = {DETIK_KUNCI};
        btnMasuk.setEnabled(false);
        tampilError("Terlalu banyak percobaan. Coba lagi dalam " + sisa[0] + " detik.");
        timerKunci = new Timer(1000, null);
        timerKunci.addActionListener(e -> {
            sisa[0]--;
            if (sisa[0] <= 0) {
                timerKunci.stop();
                timerKunci = null;
                gagal = 0;
                btnMasuk.setEnabled(true);
                lblError.setText(" ");
            } else {
                tampilError("Terlalu banyak percobaan. Coba lagi dalam " + sisa[0] + " detik.");
            }
        });
        timerKunci.start();
    }
}
