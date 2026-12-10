package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Kelas;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.KelasViewModel;

public class JadwalPanel extends javax.swing.JPanel {

    private final KelasViewModel vm = new KelasViewModel();
    private final DefaultTableModel tableModel;
    private String selectedKelasId = "";
    private boolean memuatFilter = false;

    public JadwalPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Kode MK", "Nama MK", "Kelas",
            "Periode", "Dosen", "Ruang", "Hari", "Jam", "Kapasitas", "Pertemuan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblData.setModel(tableModel);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.getTableHeader().setReorderingAllowed(false);

        muatCombo();

        vm.addPropertyChangeListener(evt -> {
            if ("items".equals(evt.getPropertyName())) {
                refreshTable();
            }
            if ("message".equals(evt.getPropertyName())) {
                tampilkanPesan();
            }
        });

        cmbFilterPeriode.addActionListener(e -> {
            if (!memuatFilter) {
                vm.loadByPeriode(PanelKit.selectedId(cmbFilterPeriode));
            }
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        btnTambah.addActionListener(e -> {
            if (vm.save(id(cmbMk), txtHurufKelas.getText(), id(cmbPeriode), id(cmbDosen),
                    id(cmbRuang), (String) cmbHari.getSelectedItem(), txtJamMulai.getText(),
                    txtJamSelesai.getText(), txtKapasitas.getText(),
                    txtJmlPertemuan.getText())) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e -> vm.update(selectedKelasId, id(cmbMk),
                txtHurufKelas.getText(), id(cmbPeriode), id(cmbDosen), id(cmbRuang),
                (String) cmbHari.getSelectedItem(), txtJamMulai.getText(),
                txtJamSelesai.getText(), txtKapasitas.getText(), txtJmlPertemuan.getText()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus kelas yang dipilih?")
                    && vm.delete(selectedKelasId)) {
                bersihkanForm();
            }
        });
        btnBersihkan.addActionListener(e -> bersihkanForm());

        vm.load();
    }

    private String id(javax.swing.JComboBox<ComboItem> c) {
        return PanelKit.selectedId(c);
    }

    private void muatCombo() {
        PanelKit.fill(cmbMk, vm.getMkOptions());
        PanelKit.fill(cmbDosen, vm.getDosenOptions());
        PanelKit.fill(cmbRuang, vm.getRuangOptions());
        cmbRuang.insertItemAt(new ComboItem("", "(tanpa ruang)"), 0);
        cmbRuang.setSelectedIndex(0);
        PanelKit.fill(cmbPeriode, vm.getPeriodeOptions());
        pilihPeriodeAktif();

        memuatFilter = true;
        PanelKit.fill(cmbFilterPeriode, vm.getPeriodeOptions());
        cmbFilterPeriode.insertItemAt(new ComboItem("", "Semua periode"), 0);
        cmbFilterPeriode.setSelectedIndex(0);
        memuatFilter = false;
    }

    private void pilihPeriodeAktif() {
        for (int i = 0; i < cmbPeriode.getItemCount(); i++) {
            if (((ComboItem) cmbPeriode.getItemAt(i)).getLabel().contains("(aktif)")) {
                cmbPeriode.setSelectedIndex(i);
                return;
            }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Kelas k : vm.getItems()) {
            tableModel.addRow(new Object[]{k.getKelasId(), k.getKodeMk(), k.getNamaMk(),
                k.getHurufKelas(), k.getTahunAjaran() + "/" + k.getSemester(), k.getNamaDosen(),
                PanelKit.nz(k.getKodeRuang()), k.getHari(),
                k.getJamMulai() + "-" + k.getJamSelesai(), k.getKapasitas(), k.getJmlPertemuan()});
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= vm.getItems().size()) {
            return;
        }
        Kelas k = vm.getItems().get(baris);
        selectedKelasId = String.valueOf(k.getKelasId());
        PanelKit.selectById(cmbMk, k.getKodeMk());
        PanelKit.selectById(cmbPeriode, String.valueOf(k.getPeriodeId()));
        PanelKit.selectById(cmbDosen, k.getKodeDosen());
        PanelKit.selectById(cmbRuang, k.getKodeRuang());
        txtHurufKelas.setText(k.getHurufKelas());
        cmbHari.setSelectedItem(k.getHari());
        txtJamMulai.setText(k.getJamMulai().toString());
        txtJamSelesai.setText(k.getJamSelesai().toString());
        txtKapasitas.setText(String.valueOf(k.getKapasitas()));
        txtJmlPertemuan.setText(String.valueOf(k.getJmlPertemuan()));
    }

    private void bersihkanForm() {
        tblData.clearSelection();
        selectedKelasId = "";
        txtHurufKelas.setText("");
        txtJamMulai.setText("");
        txtJamSelesai.setText("");
        txtKapasitas.setText("");
        txtJmlPertemuan.setText("16");
        cmbHari.setSelectedIndex(0);
        cmbRuang.setSelectedIndex(0);
        pilihPeriodeAktif();
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage() == null || vm.getMessage().isEmpty()
                ? " " : vm.getMessage());
        lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblMk = new javax.swing.JLabel();
        cmbMk = new javax.swing.JComboBox();
        lblPeriode = new javax.swing.JLabel();
        cmbPeriode = new javax.swing.JComboBox();
        lblDosen = new javax.swing.JLabel();
        cmbDosen = new javax.swing.JComboBox();
        lblRuang = new javax.swing.JLabel();
        cmbRuang = new javax.swing.JComboBox();
        lblHurufKelas = new javax.swing.JLabel();
        txtHurufKelas = new javax.swing.JTextField();
        lblHari = new javax.swing.JLabel();
        cmbHari = new javax.swing.JComboBox();
        lblJamMulai = new javax.swing.JLabel();
        txtJamMulai = new javax.swing.JTextField();
        lblJamSelesai = new javax.swing.JLabel();
        txtJamSelesai = new javax.swing.JTextField();
        lblKapasitas = new javax.swing.JLabel();
        txtKapasitas = new javax.swing.JTextField();
        lblJmlPertemuan = new javax.swing.JLabel();
        txtJmlPertemuan = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        lblFilter = new javax.swing.JLabel();
        cmbFilterPeriode = new javax.swing.JComboBox();
        scrollData = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblMk.setText("Mata Kuliah");

        lblPeriode.setText("Periode");

        lblDosen.setText("Dosen");

        lblRuang.setText("Ruang");

        lblHurufKelas.setText("Huruf Kelas");

        txtHurufKelas.setColumns(4);

        lblHari.setText("Hari");

        cmbHari.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu" }));

        lblJamMulai.setText("Jam Mulai (HH:mm)");

        txtJamMulai.setColumns(8);

        lblJamSelesai.setText("Jam Selesai (HH:mm)");

        txtJamSelesai.setColumns(8);

        lblKapasitas.setText("Kapasitas");

        txtKapasitas.setColumns(5);

        lblJmlPertemuan.setText("Jumlah Pertemuan");

        txtJmlPertemuan.setColumns(5);
        txtJmlPertemuan.setText("16");

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        lblFilter.setText("Filter periode:");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Kode MK", "Nama MK", "Kelas", "Periode", "Dosen", "Ruang", "Hari", "Jam", "Kapasitas", "Pertemuan"
            }
        ));
        scrollData.setViewportView(tblData);

        lblStatus.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 780, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblMk)
                                    .addComponent(cmbMk, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblPeriode)
                                    .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblDosen)
                                    .addComponent(cmbDosen, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblRuang)
                                    .addComponent(cmbRuang, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblHurufKelas)
                                    .addComponent(txtHurufKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblHari)
                                    .addComponent(cmbHari, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblJamMulai)
                                    .addComponent(txtJamMulai, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblJamSelesai)
                                    .addComponent(txtJamSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblKapasitas)
                                        .addComponent(txtKapasitas, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblJmlPertemuan)
                                        .addComponent(txtJmlPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnTambah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnUbah)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHapus)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnBersihkan))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblFilter)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbFilterPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblStatus))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMk)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbMk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblPeriode)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDosen)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbDosen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblRuang)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbRuang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblHurufKelas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHurufKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblHari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbHari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblJamMulai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtJamMulai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblJamSelesai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtJamSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblKapasitas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtKapasitas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblJmlPertemuan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtJmlPertemuan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersihkan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblFilter)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFilterPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 220, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGap(8, 8, 8))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox cmbDosen;
    private javax.swing.JComboBox cmbFilterPeriode;
    private javax.swing.JComboBox cmbHari;
    private javax.swing.JComboBox cmbMk;
    private javax.swing.JComboBox cmbPeriode;
    private javax.swing.JComboBox cmbRuang;
    private javax.swing.JLabel lblDosen;
    private javax.swing.JLabel lblFilter;
    private javax.swing.JLabel lblHari;
    private javax.swing.JLabel lblHurufKelas;
    private javax.swing.JLabel lblJamMulai;
    private javax.swing.JLabel lblJamSelesai;
    private javax.swing.JLabel lblJmlPertemuan;
    private javax.swing.JLabel lblKapasitas;
    private javax.swing.JLabel lblMk;
    private javax.swing.JLabel lblPeriode;
    private javax.swing.JLabel lblRuang;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtHurufKelas;
    private javax.swing.JTextField txtJamMulai;
    private javax.swing.JTextField txtJamSelesai;
    private javax.swing.JTextField txtJmlPertemuan;
    private javax.swing.JTextField txtKapasitas;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
