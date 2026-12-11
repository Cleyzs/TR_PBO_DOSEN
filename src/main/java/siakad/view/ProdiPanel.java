package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Prodi;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.ProdiViewModel;

public class ProdiPanel extends javax.swing.JPanel {

    private final ProdiViewModel vm = new ProdiViewModel();
    private final DefaultTableModel tableModel;

    public ProdiPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Program Studi", "Fakultas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblData.setModel(tableModel);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.getTableHeader().setReorderingAllowed(false);

        isiComboFakultas();

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        btnTambah.addActionListener(e -> {
            if (vm.save(txtNamaProdi.getText(), idComboTerpilih())) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e ->
                vm.update(txtId.getText(), txtNamaProdi.getText(), idComboTerpilih()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus program studi yang dipilih?")) {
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

    private void isiComboFakultas() {
        cmbFakultas.removeAllItems();
        for (ComboItem item : vm.getFakultasOptions()) {
            cmbFakultas.addItem(item);
        }
    }

    private String idComboTerpilih() {
        ComboItem item = (ComboItem) cmbFakultas.getSelectedItem();
        return item == null ? "" : item.getId();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Prodi p : vm.getItems()) {
            tableModel.addRow(new Object[]{p.getProdiId(), p.getNamaProdi(), p.getNamaFakultas()});
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= tableModel.getRowCount()) {
            return;
        }
        txtId.setText(String.valueOf(tableModel.getValueAt(baris, 0)));
        txtNamaProdi.setText(String.valueOf(tableModel.getValueAt(baris, 1)));

        Object namaFakultas = tableModel.getValueAt(baris, 2);
        for (int i = 0; i < cmbFakultas.getItemCount(); i++) {
            ComboItem item = (ComboItem) cmbFakultas.getItemAt(i);
            if (item.getLabel().equals(namaFakultas)) {
                cmbFakultas.setSelectedIndex(i);
                break;
            }
        }
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtNamaProdi.setText("");
        if (cmbFakultas.getItemCount() > 0) {
            cmbFakultas.setSelectedIndex(0);
        }
        tblData.clearSelection();
        txtNamaProdi.requestFocusInWindow();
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
        lblNamaProdi = new javax.swing.JLabel();
        txtNamaProdi = new javax.swing.JTextField();
        lblFakultas = new javax.swing.JLabel();
        cmbFakultas = new javax.swing.JComboBox();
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

        lblNamaProdi.setText("Nama Program Studi");

        txtNamaProdi.setColumns(28);

        lblFakultas.setText("Fakultas");

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Program Studi", "Fakultas"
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
                    .addComponent(txtNamaProdi, javax.swing.GroupLayout.PREFERRED_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(cmbFakultas, javax.swing.GroupLayout.PREFERRED_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 480, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblId)
                        .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNamaProdi)
                        .addComponent(lblFakultas)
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
                .addComponent(lblNamaProdi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNamaProdi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblFakultas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFakultas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
    private javax.swing.JComboBox cmbFakultas;
    private javax.swing.JLabel lblFakultas;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblNamaProdi;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNamaProdi;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
