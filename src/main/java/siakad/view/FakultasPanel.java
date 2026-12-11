package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Fakultas;
import siakad.util.DialogUtil;
import siakad.viewmodel.FakultasViewModel;

public class FakultasPanel extends javax.swing.JPanel {

    private final FakultasViewModel vm = new FakultasViewModel();
    private final DefaultTableModel tableModel;

    public FakultasPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Nama Fakultas"}, 0) {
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
            if (vm.save(txtNama.getText())) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e -> vm.update(txtId.getText(), txtNama.getText()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus data fakultas yang dipilih?")) {
                vm.delete(txtId.getText());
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
        for (Fakultas f : vm.getItems()) {
            tableModel.addRow(new Object[]{f.getFakultasId(), f.getNama()});
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= tableModel.getRowCount()) {
            return;
        }
        txtId.setText(String.valueOf(tableModel.getValueAt(baris, 0)));
        txtNama.setText(String.valueOf(tableModel.getValueAt(baris, 1)));
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtNama.setText("");
        tblData.clearSelection();
        txtNama.requestFocusInWindow();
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
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        scrollData = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblId.setText("ID");

        txtId.setEditable(false);
        txtId.setColumns(6);

        lblNama.setText("Nama Fakultas");

        txtNama.setColumns(28);

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nama Fakultas"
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
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 480, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblId)
                        .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNama)
                        .addComponent(lblStatus))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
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
                .addComponent(lblNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersihkan))
                .addGap(99, 99, 99)
                .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 260, Short.MAX_VALUE)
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
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNama;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
