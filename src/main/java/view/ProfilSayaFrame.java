package view;

import dao.UserDAO;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.PasswordUtil;
import util.UserSession;

public class ProfilSayaFrame extends JFrame {

    // ================= COLOR PALETTE (sama dengan Dashboard) =================
    private static final Color NAVY = new Color(15, 35, 70);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color BLUE_HOVER = new Color(29, 78, 216);
    private static final Color BG = new Color(241, 245, 249);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color SOFT_BG = new Color(248, 250, 252);
    private static final Color BORDER = new Color(226, 232, 240);
    private static final Color GREEN = new Color(5, 150, 105);
    private static final Color RED = new Color(220, 38, 38);

    private static final char HIDDEN_CHAR = '\u2022';

    // ================= DATA =================
    private final UserDAO dao = new UserDAO();
    private final User sessionUser;
    private String fotoPath;

    // ================= KOMPONEN =================
    private final JLabel lblFoto = new JLabel();
    private final JTextField txtUsername = new JTextField();
    private final JTextField txtRole = new JTextField();
    private final JTextField txtStatus = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JPasswordField txtLama = new JPasswordField();
    private final JPasswordField txtBaru = new JPasswordField();
    private final JPasswordField txtKonfirmasi = new JPasswordField();

    // ================= CONSTRUCTOR =================
    public ProfilSayaFrame() {
        this(UserSession.getCurrentUser());   // data profil langsung dari session login
    }

    public ProfilSayaFrame(User sessionUser) {
        this.sessionUser = sessionUser;
        setTitle("SIKURSUS | Profil Saya");
        setSize(640, 800);
        setMinimumSize(new Dimension(580, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        build();
        loadData();
    }

    // ==================================================
    // BUILD UI
    // ==================================================
    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(22, 28, 22, 28));

        body.add(buildProfileCard());
        body.add(Box.createVerticalStrut(18));
        body.add(buildPasswordCard());

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JLabel title = new JLabel("Profil Saya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Kelola data diri dan keamanan akun Anda.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(147, 197, 253));

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(sub);
        return header;
    }

    // ---------- KARTU PROFIL ----------
    private JPanel buildProfileCard() {
        JPanel card = createCard("Informasi Profil");

        // Foto + tombol
        JPanel photoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 0));
        photoRow.setBackground(Color.WHITE);
        photoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblFoto.setPreferredSize(new Dimension(96, 96));

        JPanel photoInfo = new JPanel();
        photoInfo.setLayout(new BoxLayout(photoInfo, BoxLayout.Y_AXIS));
        photoInfo.setBackground(Color.WHITE);

        JLabel photoTitle = new JLabel("Foto Profil");
        photoTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        photoTitle.setForeground(TEXT);

        JLabel photoHint = new JLabel("Format JPG atau PNG. Klik Simpan Perubahan setelah memilih.");
        photoHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        photoHint.setForeground(MUTED);

        ModernButton btnFoto = new ModernButton("Pilih Foto", Color.WHITE, SOFT_BG, BLUE, true);
        btnFoto.addActionListener(e -> pilihFoto());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnWrap.setBackground(Color.WHITE);
        btnWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnWrap.add(btnFoto);

        photoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        photoInfo.add(photoTitle);
        photoInfo.add(Box.createVerticalStrut(4));
        photoInfo.add(photoHint);
        photoInfo.add(Box.createVerticalStrut(10));
        photoInfo.add(btnWrap);

        photoRow.add(lblFoto);
        photoRow.add(photoInfo);

        card.add(photoRow);
        card.add(Box.createVerticalStrut(18));

        // Form
        JPanel form = createForm();

        styleReadOnly(txtUsername);
        styleReadOnly(txtRole);
        styleReadOnly(txtStatus);
        styleField(txtNama);
        styleField(txtEmail);
        styleField(txtHp);

        addRow(form, 0, "Username", txtUsername);
        addRow(form, 1, "Role", txtRole);
        addRow(form, 2, "Status Akun", txtStatus);
        addRow(form, 3, "Nama Lengkap", txtNama);
        addRow(form, 4, "Email", txtEmail);
        addRow(form, 5, "No. HP", txtHp);

        card.add(form);
        card.add(Box.createVerticalStrut(14));

        ModernButton btnSimpan = new ModernButton("Simpan Perubahan", BLUE, BLUE_HOVER, Color.WHITE, false);
        btnSimpan.addActionListener(e -> simpanProfil());
        card.add(buttonRow(btnSimpan));

        lockHeight(card);
        return card;
    }

    // ---------- KARTU PASSWORD ----------
    private JPanel buildPasswordCard() {
        JPanel card = createCard("Ganti Password");

        JLabel hint = new JLabel("Klik ikon mata untuk melihat password yang Anda ketik.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(hint);
        card.add(Box.createVerticalStrut(12));

        JPanel form = createForm();
        addRow(form, 0, "Password Lama", passwordField(txtLama));
        addRow(form, 1, "Password Baru", passwordField(txtBaru));
        addRow(form, 2, "Konfirmasi Password Baru", passwordField(txtKonfirmasi));

        card.add(form);
        card.add(Box.createVerticalStrut(14));

        ModernButton btnGanti = new ModernButton("Ganti Password", BLUE, BLUE_HOVER, Color.WHITE, false);
        btnGanti.addActionListener(e -> gantiPassword());
        card.add(buttonRow(btnGanti));

        lockHeight(card);
        return card;
    }

    // ==================================================
    // UI HELPERS
    // ==================================================
    private JPanel createCard(String titleText) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(14));
        return card;
    }

    private void lockHeight(JPanel card) {
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        return form;
    }

    private void addRow(JPanel form, int row, String label, JComponent comp) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 0, 6, 14);

        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT);
        l.setPreferredSize(new Dimension(175, 20));
        form.add(l, g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(6, 0, 6, 0);
        form.add(comp, g);
    }

    private JPanel buttonRow(JButton button) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        row.setBackground(Color.WHITE);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        row.add(button);
        return row;
    }

    private Border fieldBorder(boolean focus) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(focus ? BLUE : BORDER, 1),
                new EmptyBorder(8, 10, 8, 10));
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setCaretColor(BLUE);
        f.setBorder(fieldBorder(false));
        f.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                f.setBorder(fieldBorder(true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                f.setBorder(fieldBorder(false));
            }
        });
    }

    private void styleReadOnly(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.BOLD, 13));
        f.setForeground(MUTED);
        f.setBackground(SOFT_BG);
        f.setBorder(fieldBorder(false));
        f.setEditable(false);
        f.setFocusable(false);
    }

    /** Field password dengan ikon mata (tampilkan / sembunyikan). */
    private JPanel passwordField(JPasswordField pf) {
        pf.setEchoChar(HIDDEN_CHAR);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pf.setForeground(TEXT);
        pf.setCaretColor(BLUE);
        pf.setBorder(null);
        pf.setOpaque(false);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(fieldBorder(false));

        JButton eye = new JButton(new EyeIcon(false, MUTED));
        eye.setToolTipText("Tampilkan password");
        eye.setBorder(new EmptyBorder(0, 8, 0, 0));
        eye.setContentAreaFilled(false);
        eye.setFocusPainted(false);
        eye.setCursor(new Cursor(Cursor.HAND_CURSOR));

        eye.addActionListener(e -> {
            boolean currentlyHidden = pf.getEchoChar() != 0;
            if (currentlyHidden) {
                pf.setEchoChar((char) 0);
                eye.setIcon(new EyeIcon(true, BLUE));
                eye.setToolTipText("Sembunyikan password");
            } else {
                pf.setEchoChar(HIDDEN_CHAR);
                eye.setIcon(new EyeIcon(false, MUTED));
                eye.setToolTipText("Tampilkan password");
            }
        });

        pf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                wrap.setBorder(fieldBorder(true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                wrap.setBorder(fieldBorder(false));
            }
        });

        wrap.add(pf, BorderLayout.CENTER);
        wrap.add(eye, BorderLayout.EAST);
        return wrap;
    }

    // ==================================================
    // LOAD DATA (dari session user login)
    // ==================================================
    private void loadData() {
        try {
            User u = dao.findById(sessionUser.getIdUser());
            txtUsername.setText(u.getUsername());
            txtRole.setText(u.getRole());
            txtStatus.setText(u.isAktif() ? "AKTIF" : "NONAKTIF");
            txtStatus.setForeground(u.isAktif() ? GREEN : RED);
            txtNama.setText(u.getNamaLengkap());
            txtEmail.setText(u.getEmail());
            txtHp.setText(u.getNoHp());
            fotoPath = u.getFoto();
            tampilFoto(fotoPath);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat profil: " + ex.getMessage());
        }
    }

    // ==================================================
    // FOTO PROFIL
    // ==================================================
    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File src = fc.getSelectedFile();
                File dir = new File("foto_profil");
                dir.mkdirs();
                File dest = new File(dir, "user_" + sessionUser.getIdUser() + "_" + src.getName());
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                fotoPath = dest.getPath();
                tampilFoto(fotoPath);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyalin foto: " + ex.getMessage());
            }
        }
    }

    private void tampilFoto(String path) {
        final int size = 96;
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        boolean ada = path != null && !path.isEmpty() && new File(path).exists();

        g2.setClip(new Ellipse2D.Float(0, 0, size, size));
        if (ada) {
            ImageIcon ic = new ImageIcon(path);
            int w = ic.getIconWidth();
            int h = ic.getIconHeight();
            int s = Math.min(w, h);
            g2.drawImage(ic.getImage(), 0, 0, size, size,
                    (w - s) / 2, (h - s) / 2, (w + s) / 2, (h + s) / 2, null);
        } else {
            g2.setColor(BLUE);
            g2.fillRect(0, 0, size, size);
            String name = txtUsername.getText();
            String initial = (name == null || name.isEmpty()) ? "U" : name.substring(0, 1).toUpperCase();
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 40));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initial, (size - fm.stringWidth(initial)) / 2,
                    (size - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.setClip(null);
        g2.setColor(BORDER);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Float(1, 1, size - 2, size - 2));
        g2.dispose();

        lblFoto.setIcon(new ImageIcon(out));
    }

    // ==================================================
    // SIMPAN PROFIL
    // ==================================================
    private void simpanProfil() {
        try {
            boolean ok = dao.updateProfile(sessionUser.getIdUser(),
                    txtNama.getText().trim(), txtEmail.getText().trim(),
                    txtHp.getText().trim(), fotoPath);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Profil berhasil diperbarui.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
        }
    }

    // ==================================================
    // GANTI PASSWORD
    // ==================================================
    private void gantiPassword() {
        char[] lama = txtLama.getPassword();
        char[] baru = txtBaru.getPassword();
        char[] konf = txtKonfirmasi.getPassword();
        try {
            String hashLama = dao.getPasswordHash(sessionUser.getIdUser());

            String error = null;
            if (!PasswordUtil.verify(lama, hashLama))          error = "Password lama salah.";
            else if (new String(baru).trim().isEmpty())        error = "Password baru tidak boleh kosong.";
            else if (!Arrays.equals(baru, konf))               error = "Konfirmasi password tidak sama.";
            else if (Arrays.equals(baru, lama))                error = "Password baru tidak boleh sama dengan password lama.";

            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dao.resetPassword(sessionUser.getIdUser(), baru)) {
                JOptionPane.showMessageDialog(this,
                        "Password berhasil diganti. Silakan logout lalu login dengan password baru.");
                txtLama.setText("");
                txtBaru.setText("");
                txtKonfirmasi.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal ganti password: " + ex.getMessage());
        } finally {
            Arrays.fill(lama, '\0');
            Arrays.fill(baru, '\0');
            Arrays.fill(konf, '\0');
        }
    }

    // ==================================================
    // TOMBOL MODERN (rounded + hover)
    // ==================================================
    private static class ModernButton extends JButton {
        private final Color base;
        private final Color hover;
        private final boolean outlined;
        private boolean over = false;

        ModernButton(String text, Color base, Color hover, Color fg, boolean outlined) {
            super(text);
            this.base = base;
            this.hover = hover;
            this.outlined = outlined;

            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(fg);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 20, 0, 20));
            setPreferredSize(new Dimension(Math.max(150, getPreferredSize().width), 40));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    over = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    over = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(over ? hover : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            if (outlined) {
                g2.setColor(BLUE);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==================================================
    // IKON MATA (tanpa file gambar)
    // ==================================================
    private static class EyeIcon implements Icon {
        private final boolean slashed;
        private final Color color;

        EyeIcon(boolean slashed, Color color) {
            this.slashed = slashed;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D.Float eye = new Path2D.Float();
            eye.moveTo(x + 1, y + 8);
            eye.quadTo(x + 11, y - 2, x + 21, y + 8);
            eye.quadTo(x + 11, y + 18, x + 1, y + 8);
            g2.draw(eye);
            g2.fill(new Ellipse2D.Float(x + 8, y + 5, 6, 6));

            if (slashed) {
                g2.drawLine(x + 3, y + 14, x + 19, y + 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 22;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }
    }
}