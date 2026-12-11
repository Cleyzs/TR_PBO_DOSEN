package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Ruang;
import siakad.util.DialogUtil;
import siakad.viewmodel.RuangViewModel;

public class RuangPanel extends javax.swing.JPanel {

    private final RuangViewModel vm = new RuangViewModel();
    private final DefaultTableModel tableModel;

    public RuangPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"Kode Ruang", "Kapasitas"}, 0) {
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
            if (vm.save(txtKodeRuang.getText(), txtKapasitas.getText())) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e ->
                vm.update(txtKodeRuang.getText(), txtKapasitas.getText()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus ruang yang dipilih?")) {
                vm.delete(txtKodeRuang.getText());
            }
        });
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
        for (Ruang r : vm.getItems()) {
            tableModel.addRow(new Object[]{r.getKodeRuang(), r.getKapasitas()});
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= vm.getItems().size()) {
            return;
        }
        Ruang r = vm.getItems().get(baris);
        txtKodeRuang.setText(r.getKodeRuang());
        txtKapasitas.setText(String.valueOf(r.getKapasitas()));

        txtKodeRuang.setEditable(false);
    }

    private void bersihkanForm() {
        txtKodeRuang.setText("");
        txtKapasitas.setText("");
        txtKodeRuang.setEditable(true);
        tblData.clearSelection();
        txtKodeRuang.requestFocusInWindow();
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage());
        lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblKodeRuang = new javax.swing.JLabel();
        txtKodeRuang = new javax.swing.JTextField();
        lblKapasitas = new javax.swing.JLabel();
        txtKapasitas = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        scrollData = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblKodeRuang.setText("Kode Ruang");

        txtKodeRuang.setColumns(10);

        lblKapasitas.setText("Kapasitas");

        txtKapasitas.setColumns(8);

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode Ruang", "Kapasitas"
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
                    .addComponent(txtKodeRuang, javax.swing.GroupLayout.PREFERRED_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 480, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblKodeRuang)
                        .addComponent(lblKapasitas)
                        .addComponent(txtKapasitas, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(btnTambah)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnUbah)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnHapus)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnBersihkan))
                        .addComponent(lblStatus)))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblKodeRuang)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKodeRuang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblKapasitas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKapasitas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersihkan))
                .addGap(99, 99, 99)
                .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 240, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addContainerGap(8, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JLabel lblKapasitas;
    private javax.swing.JLabel lblKodeRuang;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtKapasitas;
    private javax.swing.JTextField txtKodeRuang;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
