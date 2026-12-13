package view;

import dao.KehadiranDAO;
import dao.PendaftaranDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;
import util.LookupItem;
import util.TableUtil;
import util.Validation;
import report.ReportService;

public class KehadiranFrame extends JFrame {

    private final JComboBox<LookupItem> pendaftaran = new JComboBox<>();

    private final JSpinner pertemuan = new JSpinner(
        new SpinnerNumberModel(1, 1, 100, 1)
    );

    private final JTextField tanggal = new JTextField(ViewUtil.today());
    private final JTextField keterangan = new JTextField();
    private final JTextField search = new JTextField(18);

    private final JComboBox<String> status = new JComboBox<>(
        new String[]{"HADIR", "IZIN", "SAKIT", "ALPA"}
    );

    private final JTable table = new JTable(
        ViewUtil.tableModel(
            "ID", "Pendaftaran", "Peserta", "Kelas",
            "Pertemuan", "Tanggal", "Status", "Keterangan"
        )
    );

    private final KehadiranDAO dao = new KehadiranDAO();

    private int selected = -1;

    private final Color BLUE = new Color(37, 99, 235);
    private final Color NAVY = new Color(15, 35, 70);
    private final Color BG = new Color(241, 245, 249);
    private final Color TEXT = new Color(30, 41, 59);
    private final Color MUTED = new Color(100, 116, 139);
    private final Color WHITE = Color.WHITE;

    public KehadiranFrame() {

        super("Kehadiran Peserta | SIKURSUS");

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        build();
        loadLookups();
        load("");
    }

    // ================= MAIN UI =================

    private void build() {

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BG);

        JLabel title = new JLabel("Kehadiran Peserta");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Catat kehadiran peserta pada setiap pertemuan kelas."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(BG);

        content.add(buildForm(), BorderLayout.NORTH);
        content.add(buildTable(), BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ================= FORM =================

    private JPanel buildForm() {

        JPanel card = createCard();

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setBackground(WHITE);

        JLabel title = new JLabel("Informasi Kehadiran");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Pilih peserta, pertemuan, dan status kehadirannya."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        JPanel fields = new JPanel(new GridLayout(2, 3, 16, 15));
        fields.setBackground(WHITE);
        fields.setBorder(new EmptyBorder(22, 0, 20, 0));

        fields.add(createField("Peserta / Pendaftaran", pendaftaran));
        fields.add(createField("Pertemuan ke-", pertemuan));
        fields.add(createField("Tanggal (yyyy-MM-dd)", tanggal));
        fields.add(createField("Status Kehadiran", status));
        fields.add(createField("Keterangan", keterangan));

        JButton simpan = createButton("Simpan", BLUE, WHITE);

        JButton ubah = createButton(
            "Ubah", new Color(5, 150, 105), WHITE
        );

        JButton hapus = createButton(
            "Hapus", new Color(220, 38, 38), WHITE
        );

        JButton reset = createButton(
            "Reset", new Color(226, 232, 240), TEXT
        );

        JButton cetakSemua = createButton(
            "Cetak Semua", new Color(124, 58, 237), WHITE
        );

        JButton cetakPeserta = createButton(
            "Cetak Peserta", new Color(234, 88, 12), WHITE
        );
        cetakPeserta.setPreferredSize(new Dimension(125, 37));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(WHITE);

        actions.add(cetakPeserta);
        actions.add(cetakSemua);
        actions.add(reset);
        actions.add(hapus);
        actions.add(ubah);
        actions.add(simpan);

        card.add(heading, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        simpan.addActionListener(e -> save());
        ubah.addActionListener(e -> update());
        hapus.addActionListener(e -> delete());
        reset.addActionListener(e -> clear());

        cetakSemua.addActionListener(e ->
            ReportService.showKehadiranSemua(this)
        );

        cetakPeserta.addActionListener(e -> printPeserta());

        getRootPane().setDefaultButton(simpan);

        return card;
    }

    // ================= TABLE =================

    private JPanel buildTable() {

        JPanel card = createCard();

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(WHITE);

        JLabel title = new JLabel("Riwayat Kehadiran");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Klik judul kolom untuk mengurutkan data."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filter.setBackground(WHITE);

        JLabel cariLabel = new JLabel("Cari");
        cariLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        cariLabel.setForeground(TEXT);

        JButton cari = createButton("Cari", BLUE, WHITE);

        styleSearchInput(search);
        search.setPreferredSize(new Dimension(220, 36));

        filter.add(cariLabel);
        filter.add(search);
        filter.add(cari);

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setBackground(WHITE);

        tableTop.add(titlePanel, BorderLayout.NORTH);
        tableTop.add(filter, BorderLayout.CENTER);

        styleTable();
        TableUtil.enableSorting(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WHITE);

        card.add(tableTop, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        cari.addActionListener(e -> load(search.getText()));
        search.addActionListener(e -> load(search.getText()));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pick();
            }
        });

        return card;
    }

    // ================= CETAK PER PESERTA =================

    private void printPeserta() {

        LookupItem p = (LookupItem) pendaftaran.getSelectedItem();

        if (p == null) {

            JOptionPane.showMessageDialog(
                this,
                "Pilih peserta / pendaftaran terlebih dahulu.",
                "Cetak Kehadiran",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ReportService.showKehadiranPeserta(this, p.getId());
    }
    
    // ================= COMPONENT HELPERS =================

    private JPanel createCard() {

        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(20, 22, 20, 22)
        ));

        return card;
    }

    private JPanel createField(String label, JComponent field) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(WHITE);

        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TEXT);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT);
        field.setBackground(new Color(248, 250, 252));

        field.setPreferredSize(new Dimension(200, 39));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));

        if (field instanceof JTextField) {

            field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(5, 10, 5, 10)
            ));
        }

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);

        return panel;
    }

    private void styleSearchInput(JTextField field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setForeground(TEXT);
        field.setBackground(new Color(248, 250, 252));

        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(5, 9, 5, 9)
        ));
    }

    private JButton createButton(String text, Color background, Color foreground) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(110, 37));

        return button;
    }

    // ================= TABLE STYLE =================

    private void styleTable() {

        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(39);
        table.setForeground(TEXT);
        table.setBackground(WHITE);

        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT);

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                JTable t, Object value, boolean selected,
                boolean focus, int row, int column
            ) {

                super.getTableCellRendererComponent(
                    t, value, selected, focus, row, column
                );

                if (selected) {
                    setBackground(new Color(219, 234, 254));
                } else {
                    setBackground(row % 2 == 0
                        ? WHITE
                        : new Color(248, 250, 252));
                }

                setForeground(TEXT);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        int[] widths = {55, 100, 170, 150, 90, 110, 90, 260};

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // ================= LOOKUP =================

    private void loadLookups() {

        try {

            pendaftaran.removeAllItems();

            for (LookupItem x : new PendaftaranDAO().lookup()) {
                pendaftaran.addItem(x);
            }

        } catch (SQLException ex) {

            ViewUtil.sqlError(this, "Memuat pilihan pendaftaran", ex);
        }
    }

    // ================= DATA =================

    private Kehadiran data() {

        LookupItem p = (LookupItem) pendaftaran.getSelectedItem();

        if (p == null) {
            throw new IllegalArgumentException("Pendaftaran wajib tersedia.");
        }

        int pert = ((Number) pertemuan.getValue()).intValue();

        if (pert < 1) {
            throw new IllegalArgumentException("Pertemuan minimal ke-1.");
        }

        Kehadiran x = new Kehadiran();

        x.setIdKehadiran(Math.max(selected, 0));
        x.setIdPendaftaran(p.getId());
        x.setPertemuan(pert);

        x.setTanggal(Validation.date(tanggal.getText(), "Tanggal"));

        x.setStatus(status.getSelectedItem().toString());

        String ket = keterangan.getText().trim();
        x.setKeterangan(ket.isEmpty() ? null : ket);

        return x;
    }

    // ================= CRUD =================

    private void save() {

        try {

            dao.insert(data());

            JOptionPane.showMessageDialog(this, "Kehadiran berhasil disimpan.");

            load("");
            clear();

        } catch (Exception ex) {

            handle(ex, "Menyimpan kehadiran");
        }
    }

    private void update() {

        if (selected < 0) {

            JOptionPane.showMessageDialog(
                this, "Pilih data kehadiran terlebih dahulu."
            );

            return;
        }

        try {

            dao.update(data());

            JOptionPane.showMessageDialog(this, "Kehadiran berhasil diperbarui.");

            load("");
            clear();

        } catch (Exception ex) {

            handle(ex, "Mengubah kehadiran");
        }
    }

    private void delete() {

        if (selected < 0) {

            JOptionPane.showMessageDialog(
                this, "Pilih data kehadiran terlebih dahulu."
            );

            return;
        }

        if (JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus data kehadiran ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            dao.delete(selected);

            JOptionPane.showMessageDialog(this, "Kehadiran berhasil dihapus.");

            load("");
            clear();

        } catch (SQLException ex) {

            ViewUtil.sqlError(this, "Menghapus kehadiran", ex);
        }
    }

    // ================= LOAD TABLE =================

    private void load(String q) {

        try {

            List<Kehadiran> list = dao.search(q);

            DefaultTableModel m = (DefaultTableModel) table.getModel();

            m.setRowCount(0);

            for (Kehadiran x : list) {

                m.addRow(new Object[]{
                    x.getIdKehadiran(),
                    x.getIdPendaftaran(),
                    x.getNamaPeserta(),
                    x.getNamaKelas(),
                    x.getPertemuan(),
                    x.getTanggal(),
                    x.getStatus(),
                    x.getKeterangan()
                });
            }

            selected = -1;

        } catch (SQLException ex) {

            ViewUtil.sqlError(this, "Memuat kehadiran", ex);
        }
    }

    // ================= SELECT ROW =================

    private void pick() {

        int row = table.getSelectedRow();

        if (row < 0) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        DefaultTableModel m = (DefaultTableModel) table.getModel();

        selected = Integer.parseInt(m.getValueAt(modelRow, 0).toString());

        int pid = Integer.parseInt(m.getValueAt(modelRow, 1).toString());
        ViewUtil.selectLookup(pendaftaran, pid);

        pertemuan.setValue(
            Integer.parseInt(m.getValueAt(modelRow, 4).toString())
        );

        tanggal.setText(m.getValueAt(modelRow, 5).toString());

        status.setSelectedItem(m.getValueAt(modelRow, 6));

        Object ket = m.getValueAt(modelRow, 7);
        keterangan.setText(ket == null ? "" : ket.toString());
    }

    // ================= RESET =================

    private void clear() {

        selected = -1;

        pertemuan.setValue(1);
        tanggal.setText(ViewUtil.today());
        keterangan.setText("");

        status.setSelectedIndex(0);

        table.clearSelection();

        loadLookups();

        pendaftaran.requestFocus();
    }

    // ================= ERROR =================

    private void handle(Exception ex, String action) {

        if (ex instanceof SQLException) {

            SQLException sql = (SQLException) ex;

            if (sql.getErrorCode() == 1062) {

                JOptionPane.showMessageDialog(
                    this,
                    "Kehadiran peserta ini untuk pertemuan tersebut sudah tercatat.\n"
                        + "Pilih datanya di tabel lalu klik Ubah.",
                    "Data Ganda",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            ViewUtil.sqlError(this, action, sql);

        } else {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }
}