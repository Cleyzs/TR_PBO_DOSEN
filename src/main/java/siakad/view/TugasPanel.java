package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Tugas;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;
import siakad.viewmodel.TugasViewModel;

public class TugasPanel extends JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final TugasViewModel vm = new TugasViewModel();

    private JComboBox<ComboItem> cmbKelas;
    private JLabel lblRoleInfo;
    private JTextField txtJudul;
    private JTextArea txaDeskripsi;
    private JTextField txtBatasKumpul;

    private JTable tblTugas;
    private DefaultTableModel tugasModel;
    private JTable tblPeserta;
    private DefaultTableModel pesertaModel;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnBersihkan;

    private JTable tblPengumpulan;
    private DefaultTableModel pengumpulanModel;
    private JTable tblBelumKumpul;
    private DefaultTableModel belumKumpulModel;
    private JTextField txtNilaiTugas;
    private JButton btnBeriNilai;

    private JLabel lblStatus;

    public TugasPanel() {
        initComponents();
        bindViewModel();
        vm.loadKelasOptions();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlTop.setBorder(BorderFactory.createTitledBorder("Pilih Kelas Kuliah"));
        pnlTop.add(new JLabel("Kelas:"));
        cmbKelas = new JComboBox<>();
        pnlTop.add(cmbKelas);

        lblRoleInfo = new JLabel();
        lblRoleInfo.setFont(lblRoleInfo.getFont().deriveFont(Font.ITALIC));
        if ("dosen".equalsIgnoreCase(Session.getRole())) {
            lblRoleInfo.setText("  (Mode Dosen: " + Session.getKodeDosen() + ")");
        } else {
            lblRoleInfo.setText("  (Mode Admin: Semua Kelas)");
        }
        pnlTop.add(lblRoleInfo);
        add(pnlTop, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Kelola Tugas & Peserta Kelas", buildTabTugas());
        tabs.addTab("2. Pengumpulan & Nilai Tugas", buildTabPengumpulan());
        add(tabs, BorderLayout.CENTER);

        lblStatus = new JLabel("Siap.");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(lblStatus, BorderLayout.SOUTH);

        cmbKelas.addActionListener(e -> {
            ComboItem item = (ComboItem) cmbKelas.getSelectedItem();
            if (item != null) {
                bersihkanForm();
                vm.loadByKelas(item.getId());
            }
        });
    }

    private JPanel buildTabTugas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder("Form Tugas"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlForm.add(new JLabel("Judul Tugas:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtJudul = new JTextField(30);
        pnlForm.add(txtJudul, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        pnlForm.add(new JLabel("Batas Kumpul (yyyy-MM-dd HH:mm):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtBatasKumpul = new JTextField(20);
        pnlForm.add(txtBatasKumpul, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        pnlForm.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0;
        txaDeskripsi = new JTextArea(3, 30);
        pnlForm.add(new JScrollPane(txaDeskripsi), gbc);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnBersihkan = new JButton("Bersihkan");
        pnlBtns.add(btnTambah);
        pnlBtns.add(btnUbah);
        pnlBtns.add(btnHapus);
        pnlBtns.add(btnBersihkan);

        gbc.gridx = 1; gbc.gridy = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        pnlForm.add(pnlBtns, gbc);

        panel.add(pnlForm, BorderLayout.NORTH);

        JPanel pnlTables = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel pnlTblTugas = new JPanel(new BorderLayout());
        pnlTblTugas.setBorder(BorderFactory.createTitledBorder("Daftar Tugas (Klik baris untuk ubah/nilai)"));
        tugasModel = new DefaultTableModel(new String[]{"ID", "Judul", "Batas Kumpul", "Dibuat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTugas = new JTable(tugasModel);
        tblTugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pnlTblTugas.add(new JScrollPane(tblTugas), BorderLayout.CENTER);

        JPanel pnlTblPeserta = new JPanel(new BorderLayout());
        pnlTblPeserta.setBorder(BorderFactory.createTitledBorder("Peserta Kuliah Kelas Ini"));
        pesertaModel = new DefaultTableModel(new String[]{"NIM", "Nama", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPeserta = new JTable(pesertaModel);
        pnlTblPeserta.add(new JScrollPane(tblPeserta), BorderLayout.CENTER);

        pnlTables.add(pnlTblTugas);
        pnlTables.add(pnlTblPeserta);
        panel.add(pnlTables, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> {
            if (vm.save(txtJudul.getText(), txaDeskripsi.getText(), txtBatasKumpul.getText())) {
                bersihkanForm();
            }
        });

        btnUbah.addActionListener(e -> {
            int row = tblTugas.getSelectedRow();
            String id = row >= 0 ? tugasModel.getValueAt(row, 0).toString() : "";
            if (vm.update(id, txtJudul.getText(), txaDeskripsi.getText(), txtBatasKumpul.getText())) {
                bersihkanForm();
            }
        });

        btnHapus.addActionListener(e -> {
            int row = tblTugas.getSelectedRow();
            if (row < 0) {
                vm.delete("");
                return;
            }
            if (DialogUtil.confirm(this, "Hapus tugas terpilih?")) {
                String id = tugasModel.getValueAt(row, 0).toString();
                if (vm.delete(id)) {
                    bersihkanForm();
                }
            }
        });

        btnBersihkan.addActionListener(e -> bersihkanForm());

        tblTugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblTugas.getSelectedRow();
                if (row >= 0 && row < vm.getItems().size()) {
                    Tugas t = vm.getItems().get(row);
                    txtJudul.setText(t.getJudul());
                    txaDeskripsi.setText(t.getDeskripsi());
                    txtBatasKumpul.setText(t.getBatasKumpul() != null ? t.getBatasKumpul().format(FMT) : "");
                    vm.loadPengumpulan(String.valueOf(t.getTugasId()));
                }
            }
        });

        return panel;
    }

    private JPanel buildTabPengumpulan() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel pnlTables = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel pnlSudah = new JPanel(new BorderLayout());
        pnlSudah.setBorder(BorderFactory.createTitledBorder("Sudah Mengumpulkan Tugas"));
        pengumpulanModel = new DefaultTableModel(
            new String[]{"ID", "NIM", "Nama", "Waktu Kumpul", "Status", "Nilai", "Jawaban"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPengumpulan = new JTable(pengumpulanModel);
        tblPengumpulan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pnlSudah.add(new JScrollPane(tblPengumpulan), BorderLayout.CENTER);

        JPanel pnlNilai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlNilai.add(new JLabel("Nilai Tugas (0 - 100):"));
        txtNilaiTugas = new JTextField(10);
        btnBeriNilai = new JButton("Simpan Nilai");
        pnlNilai.add(txtNilaiTugas);
        pnlNilai.add(btnBeriNilai);
        pnlSudah.add(pnlNilai, BorderLayout.SOUTH);

        JPanel pnlBelum = new JPanel(new BorderLayout());
        pnlBelum.setBorder(BorderFactory.createTitledBorder("Belum Mengumpulkan Tugas"));
        belumKumpulModel = new DefaultTableModel(new String[]{"NIM", "Nama"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBelumKumpul = new JTable(belumKumpulModel);
        pnlBelum.add(new JScrollPane(tblBelumKumpul), BorderLayout.CENTER);

        pnlTables.add(pnlSudah);
        pnlTables.add(pnlBelum);
        panel.add(pnlTables, BorderLayout.CENTER);

        tblPengumpulan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblPengumpulan.getSelectedRow();
                if (row >= 0) {
                    String nilai = pengumpulanModel.getValueAt(row, 5).toString();
                    txtNilaiTugas.setText("-".equals(nilai) ? "" : nilai);
                }
            }
        });

        btnBeriNilai.addActionListener(e -> {
            int row = tblPengumpulan.getSelectedRow();
            String pengumpulanId = row >= 0 ? pengumpulanModel.getValueAt(row, 0).toString() : "";
            vm.beriNilai(pengumpulanId, txtNilaiTugas.getText());
        });

        return panel;
    }

    private void bersihkanForm() {
        txtJudul.setText("");
        txaDeskripsi.setText("");
        txtBatasKumpul.setText("");
        txtNilaiTugas.setText("");
        tblTugas.clearSelection();
    }

    private void bindViewModel() {
        vm.addPropertyChangeListener(evt -> {
            switch (evt.getPropertyName()) {
                case "kelasOptions":
                    cmbKelas.removeAllItems();
                    for (ComboItem item : vm.getKelasOptions()) {
                        cmbKelas.addItem(item);
                    }
                    break;
                case "items":
                    tugasModel.setRowCount(0);
                    for (Tugas t : vm.getItems()) {
                        tugasModel.addRow(new Object[]{
                            t.getTugasId(),
                            t.getJudul(),
                            t.getBatasKumpul() != null ? t.getBatasKumpul().format(FMT) : "-",
                            t.getTglDibuat() != null ? t.getTglDibuat().format(FMT) : "-"
                        });
                    }
                    break;
                case "peserta":
                    pesertaModel.setRowCount(0);
                    for (String[] p : vm.getPeserta()) {
                        pesertaModel.addRow(p);
                    }
                    break;
                case "pengumpulan":
                    pengumpulanModel.setRowCount(0);
                    for (String[] p : vm.getPengumpulan()) {
                        pengumpulanModel.addRow(p);
                    }
                    belumKumpulModel.setRowCount(0);
                    for (String[] b : vm.getBelumKumpul()) {
                        belumKumpulModel.addRow(b);
                    }
                    break;
                case "message":
                    lblStatus.setText(vm.getMessage());
                    lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0, 128, 0));
                    break;
            }
        });
    }
}