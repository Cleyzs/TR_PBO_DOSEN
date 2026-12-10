package siakad.view;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import siakad.model.KelasTersedia;
import siakad.model.KstRow;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;
import siakad.util.UiTheme;
import siakad.viewmodel.KstViewModel;

public class KstPanel extends javax.swing.JPanel {

    private final KstViewModel vm = new KstViewModel();
    private DefaultTableModel kelasModel;
    private DefaultTableModel kstModel;

    public KstPanel() {
        initComponents();

        UiTheme.background(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        UiTheme.sectionTitle(scrollKelas, "Daftar Kelas Tersedia");
        UiTheme.sectionTitle(scrollKst, "KST Mahasiswa Periode Ini");

        UiTheme.strong(lblPeriodeAktif);
        UiTheme.strong(lblPeriode, UiTheme.PRIMARY);
        UiTheme.strong(lblMahasiswaLabel);
        UiTheme.strong(lblMahasiswa);
        UiTheme.combo(cmbMahasiswa);
        UiTheme.strong(lblTotalSks, UiTheme.PRIMARY);
        UiTheme.primaryButton(btnAmbil);
        UiTheme.dangerButton(btnBatalkan);
        UiTheme.statusChip(lblStatus, "Siap.");

        if ("mahasiswa".equalsIgnoreCase(Session.getRole())) {
            cmbMahasiswa.setVisible(false);
            lblMahasiswaLabel.setVisible(false);
            lblMahasiswa.setText(Session.getNim() + " (" + Session.getUsername() + ")");
        } else {
            lblMahasiswa.setVisible(false);
        }

        kelasModel = new DefaultTableModel(new Object[]{"Kode MK", "Mata Kuliah", "SKS",
            "Kelas", "Dosen", "Hari", "Jam", "Ruang", "Kuota", "Terisi", "Sisa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKelas.setModel(kelasModel);
        UiTheme.styleTable(tblKelas);
        tblKelas.putClientProperty("siakad.ui.keepRenderer", Boolean.TRUE);
        tblKelas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKelas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        hasFocus, row, column);
                UiTheme.zebra(c, row, isSelected);
                if (!isSelected && row < vm.getKelasTersedia().size()) {
                    c.setForeground(vm.getKelasTersedia().get(row).getSisa() <= 0
                            ? UiTheme.MUTED : UiTheme.TEXT);
                }
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return c;
            }
        });

        kstModel = new DefaultTableModel(new Object[]{"Kode MK", "Mata Kuliah", "SKS", "Kelas",
            "Dosen", "Hari", "Jam", "Status (B/U)", "Nilai"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKst.setModel(kstModel);
        UiTheme.styleTable(tblKst);
        tblKst.putClientProperty("siakad.ui.keepRenderer", Boolean.TRUE);
        tblKst.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKst.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        hasFocus, row, column);
                UiTheme.zebra(c, row, isSelected);
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return c;
            }
        });

        cmbMahasiswa.addActionListener(e -> {
            ComboItem item = (ComboItem) cmbMahasiswa.getSelectedItem();
            if (item != null) {
                vm.setNim(item.getId());
            }
        });

        btnAmbil.addActionListener(e -> {
            int baris = tblKelas.getSelectedRow();
            if (baris < 0) {
                vm.tambah("");
                return;
            }
            vm.tambah(String.valueOf(vm.getKelasTersedia().get(baris).getKelasId()));
        });

        btnBatalkan.addActionListener(e -> {
            int baris = tblKst.getSelectedRow();
            if (baris < 0) {
                vm.batalkan("");
                return;
            }
            if (DialogUtil.confirm(this, "Apakah Anda yakin ingin membatalkan mata kuliah ini dari KST?")) {
                vm.batalkan(String.valueOf(vm.getKstSaya().get(baris).getKrsId()));
            }
        });

        bindViewModel();
        vm.init();
    }

    private void bindViewModel() {
        vm.addPropertyChangeListener(evt -> {
            switch (evt.getPropertyName()) {
                case "periode":
                    lblPeriode.setText(vm.getPeriodeLabel());
                    break;
                case "mahasiswaOptions":
                    cmbMahasiswa.removeAllItems();
                    for (ComboItem item : vm.getMahasiswaOptions()) {
                        cmbMahasiswa.addItem(item);
                    }
                    break;
                case "kelas":
                    refreshKelasTable();
                    break;
                case "kst":
                    refreshKstTable();
                    break;
                case "totalSks":
                    lblTotalSks.setText("Total SKS: " + vm.getTotalSks());
                    break;
                case "message":
                    UiTheme.status(lblStatus, vm.getMessage(), vm.isError());
                    break;
            }
        });
    }

    private void refreshKelasTable() {
        kelasModel.setRowCount(0);
        for (KelasTersedia k : vm.getKelasTersedia()) {
            kelasModel.addRow(new Object[]{k.getKodeMk(), k.getNamaMk(), k.getSks(),
                k.getHurufKelas(), k.getNamaDosen(), k.getHari(), k.getJam(),
                k.getKodeRuang(), k.getKapasitas(), k.getTerisi(), k.getSisa()});
        }
    }

    private void refreshKstTable() {
        kstModel.setRowCount(0);
        for (KstRow r : vm.getKstSaya()) {
            kstModel.addRow(new Object[]{r.getKodeMk(), r.getNamaMk(), r.getSks(),
                r.getHurufKelas(), r.getNamaDosen(), r.getHari(), r.getJam(),
                r.getStatusAmbil(), r.getNilaiHuruf()});
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblPeriodeAktif = new javax.swing.JLabel();
        lblPeriode = new javax.swing.JLabel();
        lblMahasiswaLabel = new javax.swing.JLabel();
        cmbMahasiswa = new javax.swing.JComboBox();
        lblMahasiswa = new javax.swing.JLabel();
        scrollKelas = new javax.swing.JScrollPane();
        tblKelas = new javax.swing.JTable();
        btnAmbil = new javax.swing.JButton();
        scrollKst = new javax.swing.JScrollPane();
        tblKst = new javax.swing.JTable();
        lblTotalSks = new javax.swing.JLabel();
        btnBatalkan = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();

        lblPeriodeAktif.setText("Periode Aktif:");

        lblPeriode.setFont(new java.awt.Font("Dialog", 1, 12));
        lblPeriode.setText("-");

        lblMahasiswaLabel.setText("Mahasiswa:");

        lblMahasiswa.setFont(new java.awt.Font("Dialog", 1, 12));
        lblMahasiswa.setText("-");

        tblKelas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode MK", "Mata Kuliah", "SKS", "Kelas", "Dosen", "Hari", "Jam", "Ruang", "Kuota", "Terisi", "Sisa"
            }
        ));
        scrollKelas.setViewportView(tblKelas);

        btnAmbil.setText("Ambil Kelas Terpilih");

        tblKst.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode MK", "Mata Kuliah", "SKS", "Kelas", "Dosen", "Hari", "Jam", "Status (B/U)", "Nilai"
            }
        ));
        scrollKst.setViewportView(tblKst);

        lblTotalSks.setFont(new java.awt.Font("Dialog", 1, 12));
        lblTotalSks.setText("Total SKS: 0");

        btnBatalkan.setText("Batalkan KST Terpilih");

        lblStatus.setText("Siap.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPeriodeAktif)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPeriode)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblMahasiswaLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbMahasiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblMahasiswa))
                    .addComponent(scrollKelas, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnAmbil))
                    .addComponent(scrollKst, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTotalSks)
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnBatalkan))
                    .addComponent(lblStatus))
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPeriodeAktif)
                    .addComponent(lblPeriode)
                    .addComponent(lblMahasiswaLabel)
                    .addComponent(cmbMahasiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMahasiswa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollKelas, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAmbil)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollKst, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTotalSks)
                    .addComponent(btnBatalkan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGap(12, 12, 12))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAmbil;
    private javax.swing.JButton btnBatalkan;
    private javax.swing.JComboBox cmbMahasiswa;
    private javax.swing.JLabel lblMahasiswa;
    private javax.swing.JLabel lblMahasiswaLabel;
    private javax.swing.JLabel lblPeriode;
    private javax.swing.JLabel lblPeriodeAktif;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTotalSks;
    private javax.swing.JScrollPane scrollKelas;
    private javax.swing.JScrollPane scrollKst;
    private javax.swing.JTable tblKelas;
    private javax.swing.JTable tblKst;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
