package siakad.view;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Dosen;
import siakad.util.DialogUtil;
import siakad.viewmodel.DosenViewModel;

public class DosenPanel extends JPanel {

    private final DosenViewModel vm = new DosenViewModel();
    private final JTextField txtKodeDosen = new JTextField(12);
    private final JTextField txtNama = new JTextField(30);
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"dosen", "asisten"});
    private final DefaultTableModel tableModel = PanelKit.readOnlyModel("Kode Dosen", "Nama", "Tipe");
    private final JTable tblData = new JTable(tableModel);
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");

    public DosenPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridBagLayout());
        PanelKit.addRow(form, 0, "Kode Dosen", txtKodeDosen);
        PanelKit.addRow(form, 1, "Nama", txtNama);
        PanelKit.addRow(form, 2, "Tipe", cmbTipe);
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(PanelKit.buttonBar(btnTambah, btnUbah, btnHapus, btnBersihkan), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblData), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        vm.addPropertyChangeListener(evt -> {
            if ("items".equals(evt.getPropertyName())) refreshTable();
            else if ("message".equals(evt.getPropertyName())) tampilkanPesan();
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            int row = tblData.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0 || row >= vm.getItems().size()) return;
            Dosen d = vm.getItems().get(row);
            txtKodeDosen.setText(d.getKodeDosen());
            txtNama.setText(d.getNama());
            cmbTipe.setSelectedItem(d.getTipe());
            txtKodeDosen.setEnabled(false);
        });

        btnTambah.addActionListener(e -> {
            if (vm.save(txtKodeDosen.getText(), txtNama.getText(), (String) cmbTipe.getSelectedItem())) bersihkanForm();
        });
        btnUbah.addActionListener(e ->
                vm.update(txtKodeDosen.getText(), txtNama.getText(), (String) cmbTipe.getSelectedItem()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus dosen yang dipilih?") && vm.delete(txtKodeDosen.getText())) {
                bersihkanForm();
            }
        });
        btnBersihkan.addActionListener(e -> bersihkanForm());

        vm.load();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Dosen d : vm.getItems()) {
            tableModel.addRow(new Object[]{d.getKodeDosen(), d.getNama(), d.getTipe()});
        }
    }

    private void tampilkanPesan() { PanelKit.showStatus(lblStatus, vm.getMessage(), vm.isError()); }

    private void bersihkanForm() {
        tblData.clearSelection();
        txtKodeDosen.setText("");
        txtNama.setText("");
        cmbTipe.setSelectedIndex(0);
        txtKodeDosen.setEnabled(true);
    }
}
