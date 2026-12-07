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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.User;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.UserViewModel;

/**
 * Layar Pengelolaan Akun.
 *
 * Password hanya diisi saat menambah akun atau mereset password; kolom
 * password tidak pernah ditampilkan di tabel.
 */
public class UserPanel extends JPanel {

    private final JTextField txtId = new JTextField(6);
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField pwdPassword = new JPasswordField(20);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"admin", "dosen", "mahasiswa"});
    private final JComboBox<ComboItem> cmbNim = new JComboBox<>();
    private final JComboBox<ComboItem> cmbKodeDosen = new JComboBox<>();
    private final JButton btnResetPassword = new JButton("Reset Password");
    private final DefaultTableModel tableModel;
    private final JTable tblData;
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");
    private final UserViewModel vm = new UserViewModel();

    public UserPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtId.setEditable(false);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Username", "Role", "NIM", "Kode Dosen"}, 0) {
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

        isiCombo();
        aturComboSesuaiRole();
        vm.load();
    }

    private JPanel buatForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Data Akun"));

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
        panel.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        panel.add(pwdPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Role"), gbc);
        gbc.gridx = 1;
        panel.add(cmbRole, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("NIM"), gbc);
        gbc.gridx = 1;
        panel.add(cmbNim, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("Kode Dosen"), gbc);
        gbc.gridx = 1;
        panel.add(cmbKodeDosen, gbc);

        JLabel lblPetunjuk = new JLabel(
                "Password hanya dipakai saat Tambah atau Reset. Saat Ubah, password tidak diubah.");
        lblPetunjuk.setForeground(new Color(0x666666));
        gbc.gridx = 1;
        gbc.gridy = 6;
        panel.add(lblPetunjuk, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnResetPassword);
        panelTombol.add(btnBersihkan);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        panel.add(panelTombol, gbc);

        cmbRole.addActionListener(e -> aturComboSesuaiRole());

        btnTambah.addActionListener(e -> {
            if (vm.save(txtUsername.getText(), new String(pwdPassword.getPassword()),
                    (String) cmbRole.getSelectedItem(), idTerpilih(cmbNim), idTerpilih(cmbKodeDosen))) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e -> vm.update(txtId.getText(), txtUsername.getText(),
                (String) cmbRole.getSelectedItem(), idTerpilih(cmbNim), idTerpilih(cmbKodeDosen)));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus akun yang dipilih?")) {
                vm.delete(txtId.getText());
            }
        });
        btnResetPassword.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Reset password akun ini dengan isi kolom Password?")) {
                vm.resetPassword(txtId.getText(), new String(pwdPassword.getPassword()));
            }
        });
        btnBersihkan.addActionListener(e -> bersihkanForm());

        return panel;
    }

    private void isiCombo() {
        cmbNim.removeAllItems();
        for (ComboItem item : vm.getMahasiswaOptions()) {
            cmbNim.addItem(item);
        }
        cmbKodeDosen.removeAllItems();
        for (ComboItem item : vm.getDosenOptions()) {
            cmbKodeDosen.addItem(item);
        }
    }

    private void aturComboSesuaiRole() {
        boolean mahasiswa = "mahasiswa".equals(cmbRole.getSelectedItem());
        boolean dosen = "dosen".equals(cmbRole.getSelectedItem());
        cmbNim.setEnabled(mahasiswa);
        cmbKodeDosen.setEnabled(dosen);
    }

    private String idTerpilih(JComboBox<ComboItem> combo) {
        ComboItem item = (ComboItem) combo.getSelectedItem();
        return item == null ? "" : item.getId();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (User u : vm.getItems()) {
            tableModel.addRow(new Object[]{
                u.getUserId(),
                u.getUsername(),
                u.getRole(),
                u.getNim() == null ? "" : u.getNim(),
                u.getKodeDosen() == null ? "" : u.getKodeDosen()
            });
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= vm.getItems().size()) {
            return;
        }
        User u = vm.getItems().get(baris);
        txtId.setText(String.valueOf(u.getUserId()));
        txtUsername.setText(u.getUsername());
        cmbRole.setSelectedItem(u.getRole());
        pilihCombo(cmbNim, u.getNim());
        pilihCombo(cmbKodeDosen, u.getKodeDosen());

        // password tidak pernah diisi dari tabel
        pwdPassword.setText("");
        aturComboSesuaiRole();
    }

    private void pilihCombo(JComboBox<ComboItem> combo, String id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (id.equals(combo.getItemAt(i).getId())) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void bersihkanForm() {
        txtId.setText("");
        txtUsername.setText("");
        pwdPassword.setText("");
        cmbRole.setSelectedIndex(0);
        if (cmbNim.getItemCount() > 0) {
            cmbNim.setSelectedIndex(0);
        }
        if (cmbKodeDosen.getItemCount() > 0) {
            cmbKodeDosen.setSelectedIndex(0);
        }
        tblData.clearSelection();
        aturComboSesuaiRole();
        txtUsername.requestFocusInWindow();
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage());
        lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
    }
}
