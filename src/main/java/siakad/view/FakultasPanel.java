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
import siakad.model.Fakultas;
import siakad.util.DialogUtil;
import siakad.viewmodel.FakultasViewModel;

/**
 * Layar CRUD Fakultas.
 *
 * Panel ini hanya mengurus tampilan: membaca teks dari field, memanggil
 * ViewModel, lalu menampilkan hasilnya. Tidak ada SQL di sini.
 */
public class FakultasPanel extends JPanel {

    private final JTextField txtId = new JTextField(6);
    private final JTextField txtNama = new JTextField(30);
    private final DefaultTableModel tableModel;
    private final JTable tblData;
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");
    private final FakultasViewModel vm = new FakultasViewModel();

    public FakultasPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtId.setEditable(false);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Nama Fakultas"}, 0) {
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
        add(buatStatus(), BorderLayout.SOUTH);

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            isiFormDariBarisTerpilih();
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
        panel.setBorder(BorderFactory.createTitledBorder("Data Fakultas"));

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
        panel.add(new JLabel("Nama"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtNama, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(panelTombol, gbc);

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

        return panel;
    }

    private JPanel buatStatus() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(lblStatus, BorderLayout.WEST);
        return panel;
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
}
