package siakad.view;

import java.awt.Color;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Periode;
import siakad.util.DialogUtil;
import siakad.viewmodel.PeriodeViewModel;

public class PeriodePanel extends javax.swing.JPanel {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PeriodeViewModel vm = new PeriodeViewModel();
    private final DefaultTableModel tableModel;

    public PeriodePanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tahun Ajaran", "Semester", "Reg Mulai", "Reg Selesai", "Aktif"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblData.setModel(tableModel);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.getTableHeader().setReorderingAllowed(false);

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        btnTambah.addActionListener(e -> {
            if (vm.save(txtTahunAjaran.getText(), (String) cmbSemester.getSelectedItem(),
                    txtRegMulai.getText(), txtRegSelesai.getText())) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e -> vm.update(txtId.getText(), txtTahunAjaran.getText(),
                (String) cmbSemester.getSelectedItem(), txtRegMulai.getText(), txtRegSelesai.getText()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus periode yang dipilih?")) {
                vm.delete(txtId.getText());
            }
        });
        btnJadikanAktif.addActionListener(e -> vm.jadikanAktif(txtId.getText()));
        btnBersihkan.addActionListener(e -> bersihkanForm());

        vm.addPropertyChangeListener(evt -> {
            if ("items".equals(evt.getPropertyName())) {
                refreshTable();
            }
            if ("message".equals(evt.getPropertyName())) {
                tampilkanPesan();
            }
        });

        vm.load();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Periode p : vm.getItems()) {
            tableModel.addRow(new Object[]{
                p.getPeriodeId(),
                p.getTahunAjaran(),
                p.getSemester(),
                formatWaktu(p.getRegMulai()),
                formatWaktu(p.getRegSelesai()),
                p.isAktif() ? "Ya" : ""
            });
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= vm.getItems().size()) {
            return;
        }
        Periode p = vm.getItems().get(baris);
        txtId.setText(String.valueOf(p.getPeriodeId()));
        txtTahunAjaran.setText(p.getTahunAjaran());
        cmbSemester.setSelectedItem(String.valueOf(p.getSemester()));
        txtRegMulai.setText(formatWaktu(p.getRegMulai()));
        txtRegSelesai.setText(formatWaktu(p.getRegSelesai()));
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtTahunAjaran.setText("");
        cmbSemester.setSelectedIndex(0);
        txtRegMulai.setText("");
        txtRegSelesai.setText("");
        tblData.clearSelection();
        txtTahunAjaran.requestFocusInWindow();
    }

    private String formatWaktu(LocalDateTime waktu) {
        return waktu == null ? "" : waktu.format(FORMAT_WAKTU);
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage());
        lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblTahunAjaran = new javax.swing.JLabel();
        txtTahunAjaran = new javax.swing.JTextField();
        lblSemester = new javax.swing.JLabel();
        cmbSemester = new javax.swing.JComboBox();
        lblRegMulai = new javax.swing.JLabel();
        txtRegMulai = new javax.swing.JTextField();
        lblRegSelesai = new javax.swing.JLabel();
        txtRegSelesai = new javax.swing.JTextField();
        lblPetunjuk = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnJadikanAktif = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        scrollData = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblId.setText("ID");

        txtId.setEditable(false);
        txtId.setColumns(6);

        lblTahunAjaran.setText("Tahun Ajaran");

        txtTahunAjaran.setColumns(12);

        lblSemester.setText("Semester");

        cmbSemester.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "1", "2", "3" }));

        lblRegMulai.setText("Reg Mulai");

        txtRegMulai.setColumns(16);

        lblRegSelesai.setText("Reg Selesai");

        txtRegSelesai.setColumns(16);

        lblPetunjuk.setForeground(new java.awt.Color(102, 102, 102));
        lblPetunjuk.setText("Format tanggal: yyyy-MM-dd HH:mm, boleh dikosongkan.");

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnJadikanAktif.setText("Jadikan Aktif");

        btnBersihkan.setText("Bersihkan");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tahun Ajaran", "Semester", "Reg Mulai", "Reg Selesai", "Aktif"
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
                    .addComponent(txtTahunAjaran, javax.swing.GroupLayout.PREFERRED_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 520, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblId)
                        .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblTahunAjaran)
                        .addComponent(lblSemester)
                        .addComponent(cmbSemester, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblRegMulai)
                        .addComponent(txtRegMulai, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblRegSelesai)
                        .addComponent(txtRegSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblPetunjuk)
                        .addComponent(lblStatus))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnJadikanAktif)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBersihkan)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblId)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTahunAjaran)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTahunAjaran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSemester)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbSemester, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRegMulai)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRegMulai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRegSelesai)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtRegSelesai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblPetunjuk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnJadikanAktif)
                    .addComponent(btnBersihkan))
                .addGap(128, 128, 128)
                .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 200, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addContainerGap(8, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnJadikanAktif;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox cmbSemester;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblPetunjuk;
    private javax.swing.JLabel lblRegMulai;
    private javax.swing.JLabel lblRegSelesai;
    private javax.swing.JLabel lblSemester;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTahunAjaran;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtRegMulai;
    private javax.swing.JTextField txtRegSelesai;
    private javax.swing.JTextField txtTahunAjaran;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
