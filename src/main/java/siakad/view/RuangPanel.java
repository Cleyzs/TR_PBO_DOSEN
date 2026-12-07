package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Ruang;
import siakad.util.DialogUtil;
import siakad.viewmodel.RuangViewModel;

/**
 * Layar CRUD Ruang.
 *
 * Kode ruang adalah primary key, jadi saat mengubah data field kode
 * dinonaktifkan; hanya kapasitas yang bisa diubah.
 */
public class RuangPanel extends JPanel {

    private final JTextField txtKodeRuang = new JTextField(10);
    private final JTextField txtKapasitas = new JTextField(8);
    private final DefaultTableModel tableModel;
    private final JTable tblData;
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");
    private final RuangViewModel vm = new RuangViewModel();

    public RuangPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"Kode Ruang", "Kapasitas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblData = new JTable(tableModel);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.getTableHeader().setReorderingAllowed(false);

        add(buatForm(), BorderLayout.NORTH);
        add(new JScrollPane(tblData), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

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

    private JPanel buatForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Ruang"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Kode Ruang"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtKodeRuang, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Kapasitas"), gbc);
        gbc.gridx = 1;
        panel.add(txtKapasitas, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(panelTombol, gbc);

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

        return panel;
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

        // mode ubah: kode tidak boleh diubah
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
}
