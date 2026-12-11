package siakad.view;

import java.awt.Color;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Tugas;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;
import siakad.util.UiTheme;
import siakad.viewmodel.TugasViewModel;

public class TugasPanel extends javax.swing.JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final TugasViewModel vm = new TugasViewModel();
    /** True saat panel memilih baris pertama secara otomatis (bukan oleh pengguna). */
    private boolean pilihOtomatis;

    private DefaultTableModel tugasModel;
    private DefaultTableModel pesertaModel;
    private DefaultTableModel pengumpulanModel;
    private DefaultTableModel belumKumpulModel;

    public TugasPanel() {
        initComponents();

        UiTheme.background(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        UiTheme.sectionTitle(pnlTop, "Pilih Kelas Kuliah");
        UiTheme.sectionTitle(pnlForm, "Form Tugas");
        UiTheme.sectionTitle(scrollTugas, "Daftar Tugas (klik baris untuk ubah/nilai)");
        UiTheme.sectionTitle(scrollPeserta, "Peserta Kuliah Kelas Ini");
        UiTheme.sectionTitle(scrollPengumpulan, "Sudah Mengumpulkan Tugas");
        UiTheme.sectionTitle(scrollBelum, "Belum Mengumpulkan Tugas");

        UiTheme.strong(lblKelas);
        UiTheme.combo(cmbKelas);
        UiTheme.muted(lblRoleInfo);
        UiTheme.strong(lblJudul);
        UiTheme.strong(lblBatas);
        UiTheme.strong(lblDeskripsi);
        UiTheme.strong(lblNilai);
        UiTheme.field(txtJudul);
        UiTheme.field(txtBatasKumpul);
        UiTheme.field(txtNilaiTugas);
        UiTheme.field(txaDeskripsi);
        UiTheme.styleTextAreaScroll(scrollDeskripsi);
        UiTheme.primaryButton(btnTambah);
        UiTheme.primaryButton(btnUbah);
        UiTheme.dangerButton(btnHapus);
        UiTheme.ghostButton(btnBersihkan);
        UiTheme.primaryButton(btnBeriNilai);
        UiTheme.tabbedPane(tabs);
        UiTheme.statusChip(lblStatus, "Siap.");

        lblRoleInfo.setFont(lblRoleInfo.getFont().deriveFont(Font.ITALIC));
        perbaruiInfoPeserta();

        tugasModel = new DefaultTableModel(new String[]{"ID", "Judul", "Batas Kumpul", "Dibuat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTugas.setModel(tugasModel);
        tblTugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        pesertaModel = new DefaultTableModel(new String[]{"NIM", "Nama", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPeserta.setModel(pesertaModel);

        pengumpulanModel = new DefaultTableModel(
                new String[]{"ID", "NIM", "Nama", "Waktu Kumpul", "Status", "Nilai", "Jawaban"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPengumpulan.setModel(pengumpulanModel);
        tblPengumpulan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        belumKumpulModel = new DefaultTableModel(new String[]{"NIM", "Nama"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBelumKumpul.setModel(belumKumpulModel);

        UiTheme.zebraTables(tblTugas, tblPeserta, tblPengumpulan, tblBelumKumpul);
        tblTugas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPengumpulan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        cmbKelas.addActionListener(e -> {
            ComboItem item = (ComboItem) cmbKelas.getSelectedItem();
            if (item != null) {
                bersihkanForm();
                vm.loadByKelas(item.getId());
            }
        });

        btnTambah.addActionListener(e -> {
            // Peringatan ramah bila kelas belum punya peserta: tugas tidak akan
            // terlihat oleh mahasiswa mana pun hingga ada yang mengambil kelas ini.
            if (vm.getPeserta().isEmpty()) {
                if (!DialogUtil.confirm(this,
                        "Kelas ini belum memiliki peserta, sehingga tugas ini tidak akan "
                                + "terlihat oleh mahasiswa. Tetap simpan tugas?")) {
                    return;
                }
            }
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
                    // Saat pemilihan otomatis (panel baru dibuka) form TIDAK
                    // diisi, supaya tombol Tambah tidak tanpa sengaja
                    // menyimpan duplikat tugas yang sedang terpilih.
                    if (!pilihOtomatis) {
                        txtJudul.setText(t.getJudul());
                        txaDeskripsi.setText(t.getDeskripsi());
                        txtBatasKumpul.setText(t.getBatasKumpul() != null
                                ? t.getBatasKumpul().format(FMT) : "");
                    }
                    vm.loadPengumpulan(String.valueOf(t.getTugasId()));
                }
            }
        });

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

        bindViewModel();
        vm.loadKelasOptions();
    }

    private void bersihkanForm() {
        txtJudul.setText("");
        txaDeskripsi.setText("");
        txtBatasKumpul.setText("");
        txtNilaiTugas.setText("");
        tblTugas.clearSelection();
    }

    /**
     * Memperbarui label info di header agar selalu menampilkan mode aktif dan
     * jumlah peserta dari kelas yang sedang dipilih. Bila kelas kosong, label
     * ikut mengingatkan bahwa tugas tidak akan terlihat mahasiswa.
     */
    private void perbaruiInfoPeserta() {
        String mode = "dosen".equalsIgnoreCase(Session.getRole())
                ? "Mode Dosen: " + Session.getKodeDosen()
                : "Mode Admin: Semua Kelas";
        int n = vm.getPeserta().size();
        String info = mode + "  |  Peserta: " + n
                + (n == 0 ? " (kelas kosong)" : "");
        lblRoleInfo.setText(info);
        lblRoleInfo.setToolTipText(n == 0
                ? "Kelas ini belum memiliki peserta. Tugas yang disimpan tidak akan "
                        + "terlihat oleh mahasiswa sampai ada yang mengambil kelas ini."
                : "Jumlah mahasiswa yang mengambil kelas terpilih.");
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
                    // Pilih tugas pertama supaya tabel pengumpulan dan daftar
                    // belum mengumpulkan langsung terisi saat panel dibuka.
                    if (tugasModel.getRowCount() > 0 && tblTugas.getSelectedRow() < 0) {
                        pilihOtomatis = true;
                        try {
                            tblTugas.setRowSelectionInterval(0, 0);
                        } finally {
                            pilihOtomatis = false;
                        }
                    }
                    break;
                case "peserta":
                    pesertaModel.setRowCount(0);
                    for (String[] p : vm.getPeserta()) {
                        pesertaModel.addRow(p);
                    }
                    perbaruiInfoPeserta();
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
                    UiTheme.status(lblStatus, vm.getMessage(), vm.isError());
                    break;
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        lblKelas = new javax.swing.JLabel();
        cmbKelas = new javax.swing.JComboBox();
        lblRoleInfo = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        panelTabTugas = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        txtJudul = new javax.swing.JTextField();
        lblBatas = new javax.swing.JLabel();
        txtBatasKumpul = new javax.swing.JTextField();
        lblDeskripsi = new javax.swing.JLabel();
        scrollDeskripsi = new javax.swing.JScrollPane();
        txaDeskripsi = new javax.swing.JTextArea();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        scrollTugas = new javax.swing.JScrollPane();
        tblTugas = new javax.swing.JTable();
        scrollPeserta = new javax.swing.JScrollPane();
        tblPeserta = new javax.swing.JTable();
        panelTabPengumpulan = new javax.swing.JPanel();
        scrollPengumpulan = new javax.swing.JScrollPane();
        tblPengumpulan = new javax.swing.JTable();
        lblNilai = new javax.swing.JLabel();
        txtNilaiTugas = new javax.swing.JTextField();
        btnBeriNilai = new javax.swing.JButton();
        scrollBelum = new javax.swing.JScrollPane();
        tblBelumKumpul = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblKelas.setText("Kelas:");

        lblRoleInfo.setText(" ");

        javax.swing.GroupLayout pnlTopLayout = new javax.swing.GroupLayout(pnlTop);
        pnlTop.setLayout(pnlTopLayout);
        pnlTopLayout.setHorizontalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblKelas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRoleInfo)
                .addContainerGap(10, Short.MAX_VALUE))
        );
        pnlTopLayout.setVerticalGroup(
            pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlTopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblKelas)
                    .addComponent(cmbKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRoleInfo))
                .addContainerGap(6, Short.MAX_VALUE))
        );

        lblJudul.setText("Judul Tugas:");

        txtJudul.setColumns(30);

        lblBatas.setText("Batas Kumpul:");

        txtBatasKumpul.setColumns(20);

        lblDeskripsi.setText("Deskripsi:");

        txaDeskripsi.setColumns(40);
        txaDeskripsi.setLineWrap(true);
        txaDeskripsi.setRows(3);
        txaDeskripsi.setWrapStyleWord(true);
        scrollDeskripsi.setViewportView(txaDeskripsi);

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        javax.swing.GroupLayout pnlFormLayout = new javax.swing.GroupLayout(pnlForm);
        pnlForm.setLayout(pnlFormLayout);
        pnlFormLayout.setHorizontalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(lblJudul)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtJudul))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(lblBatas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBatasKumpul))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(lblDeskripsi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scrollDeskripsi))
                    .addGroup(pnlFormLayout.createSequentialGroup()
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBersihkan)))
                .addGap(8, 8, 8))
        );
        pnlFormLayout.setVerticalGroup(
            pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblJudul)
                    .addComponent(txtJudul, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatas)
                    .addComponent(txtBatasKumpul, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDeskripsi)
                    .addComponent(scrollDeskripsi, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersihkan))
                .addGap(8, 8, 8))
        );

        tblTugas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Judul", "Batas Kumpul", "Dibuat"
            }
        ));
        scrollTugas.setViewportView(tblTugas);

        tblPeserta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama", "Status"
            }
        ));
        scrollPeserta.setViewportView(tblPeserta);

        javax.swing.GroupLayout panelTabTugasLayout = new javax.swing.GroupLayout(panelTabTugas);
        panelTabTugas.setLayout(panelTabTugasLayout);
        panelTabTugasLayout.setHorizontalGroup(
            panelTabTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabTugasLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelTabTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelTabTugasLayout.createSequentialGroup()
                        .addComponent(scrollTugas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(scrollPeserta)))
                .addGap(8, 8, 8))
        );
        panelTabTugasLayout.setVerticalGroup(
            panelTabTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabTugasLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(pnlForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelTabTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTugas, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                    .addComponent(scrollPeserta, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE))
                .addGap(8, 8, 8))
        );

        tabs.addTab("1. Kelola Tugas & Peserta Kelas", panelTabTugas);

        tblPengumpulan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "NIM", "Nama", "Waktu Kumpul", "Status", "Nilai", "Jawaban"
            }
        ));
        scrollPengumpulan.setViewportView(tblPengumpulan);

        lblNilai.setText("Nilai Tugas (0 - 100):");

        txtNilaiTugas.setColumns(10);

        btnBeriNilai.setText("Simpan Nilai");

        tblBelumKumpul.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama"
            }
        ));
        scrollBelum.setViewportView(tblBelumKumpul);

        javax.swing.GroupLayout panelTabPengumpulanLayout = new javax.swing.GroupLayout(panelTabPengumpulan);
        panelTabPengumpulan.setLayout(panelTabPengumpulanLayout);
        panelTabPengumpulanLayout.setHorizontalGroup(
            panelTabPengumpulanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabPengumpulanLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(panelTabPengumpulanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPengumpulan)
                    .addGroup(panelTabPengumpulanLayout.createSequentialGroup()
                        .addComponent(lblNilai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNilaiTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBeriNilai))
                    .addComponent(scrollBelum))
                .addGap(8, 8, 8))
        );
        panelTabPengumpulanLayout.setVerticalGroup(
            panelTabPengumpulanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabPengumpulanLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(scrollPengumpulan, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelTabPengumpulanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNilai)
                    .addComponent(txtNilaiTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBeriNilai))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollBelum, javax.swing.GroupLayout.DEFAULT_SIZE, 120, Short.MAX_VALUE)
                .addGap(8, 8, 8))
        );

        tabs.addTab("2. Pengumpulan & Nilai Tugas", panelTabPengumpulan);

        lblStatus.setText("Siap.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTop, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tabs)
                    .addComponent(lblStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlTop, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabs, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGap(12, 12, 12))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBeriNilai;
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox cmbKelas;
    private javax.swing.JLabel lblBatas;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKelas;
    private javax.swing.JLabel lblNilai;
    private javax.swing.JLabel lblRoleInfo;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel panelTabPengumpulan;
    private javax.swing.JPanel panelTabTugas;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrollBelum;
    private javax.swing.JScrollPane scrollDeskripsi;
    private javax.swing.JScrollPane scrollPengumpulan;
    private javax.swing.JScrollPane scrollPeserta;
    private javax.swing.JScrollPane scrollTugas;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblBelumKumpul;
    private javax.swing.JTable tblPengumpulan;
    private javax.swing.JTable tblPeserta;
    private javax.swing.JTable tblTugas;
    private javax.swing.JTextArea txaDeskripsi;
    private javax.swing.JTextField txtBatasKumpul;
    private javax.swing.JTextField txtJudul;
    private javax.swing.JTextField txtNilaiTugas;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
