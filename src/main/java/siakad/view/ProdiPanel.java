package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Prodi;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.ProdiViewModel;

/**
 * Layar CRUD Program Studi.
 */
public class ProdiPanel extends JPanel {

    private final JTextField txtId = new JTextField(6);
    private final JTextField txtNamaProdi = new JTextField(28);
    private final JComboBox<ComboItem> cmbFakultas = new JComboBox<>();
    private final DefaultTableModel tableModel;
    private final JTable tblData;
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");
    private final ProdiViewModel vm = new ProdiViewModel();

    public ProdiPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtId.setEditable(false);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Program Studi", "Fakultas"}, 0) {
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

        isiComboFakultas();
        vm.load();
    }

    private JPanel buatForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Program Studi"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("ID"), gbc);
        gbc.gridx = 1;
        panel.add(txtId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Nama Prodi"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtNamaProdi, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Fakultas"), gbc);
        gbc.gridx = 1;
        panel.add(cmbFakultas, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(panelTombol, gbc);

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

        return panel;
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

        // pilih fakultas yang sesuai dengan baris ini
        Object namaFakultas = tableModel.getValueAt(baris, 2);
        for (int i = 0; i < cmbFakultas.getItemCount(); i++) {
            ComboItem item = cmbFakultas.getItemAt(i);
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
}
