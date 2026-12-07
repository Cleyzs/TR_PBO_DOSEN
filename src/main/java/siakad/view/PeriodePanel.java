package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import siakad.model.Periode;
import siakad.util.DialogUtil;
import siakad.viewmodel.PeriodeViewModel;

/**
 * Layar CRUD Periode Kuliah, termasuk tombol "Jadikan Aktif".
 */
public class PeriodePanel extends JPanel {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JTextField txtId = new JTextField(6);
    private final JTextField txtTahunAjaran = new JTextField(12);
    private final JComboBox<String> cmbSemester = new JComboBox<>(new String[]{"1", "2", "3"});
    private final JTextField txtRegMulai = new JTextField(16);
    private final JTextField txtRegSelesai = new JTextField(16);
    private final JButton btnJadikanAktif = new JButton("Jadikan Aktif");
    private final DefaultTableModel tableModel;
    private final JTable tblData;
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");
    private final PeriodeViewModel vm = new PeriodeViewModel();

    public PeriodePanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtId.setEditable(false);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tahun Ajaran", "Semester", "Reg Mulai", "Reg Selesai", "Aktif"}, 0) {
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
        panel.setBorder(BorderFactory.createTitledBorder("Data Periode Kuliah"));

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
        panel.add(new JLabel("Tahun Ajaran"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtTahunAjaran, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Semester"), gbc);
        gbc.gridx = 1;
        panel.add(cmbSemester, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Reg Mulai"), gbc);
        gbc.gridx = 1;
        panel.add(txtRegMulai, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Reg Selesai"), gbc);
        gbc.gridx = 1;
        panel.add(txtRegSelesai, gbc);

        JLabel lblPetunjuk = new JLabel("Format tanggal: yyyy-MM-dd HH:mm, boleh dikosongkan.");
        lblPetunjuk.setForeground(new Color(0x666666));
        gbc.gridx = 1;
        gbc.gridy = 5;
        panel.add(lblPetunjuk, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnJadikanAktif);
        panelTombol.add(btnBersihkan);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(panelTombol, gbc);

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

        return panel;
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
        txtRegMulai.setText(formatWaktuUntukInput(p.getRegMulai()));
        txtRegSelesai.setText(formatWaktuUntukInput(p.getRegSelesai()));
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

    private String formatWaktuUntukInput(LocalDateTime waktu) {
        return waktu == null ? "" : waktu.format(FORMAT_WAKTU);
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage());
        lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
    }
}
