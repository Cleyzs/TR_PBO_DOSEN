package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.User;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.UserViewModel;

/**
 * Layar Pengelolaan Akun.
 *
 * Komponen dibuat lewat Form Editor (tab Design). Password hanya diisi saat
 * menambah akun atau mereset password; kolom password tidak pernah
 * ditampilkan di tabel.
 */
public class UserPanel extends javax.swing.JPanel {

    private final UserViewModel vm = new UserViewModel();
    private final DefaultTableModel tableModel;

    /**
     * Creates new form UserPanel
     */
    public UserPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Username", "Role", "NIM", "Kode Dosen"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblData.setModel(tableModel);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.getTableHeader().setReorderingAllowed(false);

        isiCombo();
        aturComboSesuaiRole();

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });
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

    private String idTerpilih(JComboBox combo) {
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

    private void pilihCombo(JComboBox combo, String id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem item = (ComboItem) combo.getItemAt(i);
            if (id.equals(item.getId())) {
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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        pwdPassword = new javax.swing.JPasswordField();
        lblRole = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();
        lblNim = new javax.swing.JLabel();
        cmbNim = new javax.swing.JComboBox<>();
        lblKodeDosen = new javax.swing.JLabel();
        cmbKodeDosen = new javax.swing.JComboBox<>();
        lblPetunjuk = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnResetPassword = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        scrollData = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblId.setText("ID");

        txtId.setEditable(false);
        txtId.setColumns(6);

        lblUsername.setText("Username");

        txtUsername.setColumns(20);

        lblPassword.setText("Password");

        pwdPassword.setColumns(20);

        lblRole.setText("Role");

        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "admin", "dosen", "mahasiswa" }));

        lblNim.setText("NIM");

        lblKodeDosen.setText("Kode Dosen");

        lblPetunjuk.setForeground(new java.awt.Color(102, 102, 102));
        lblPetunjuk.setText("Password hanya dipakai saat Tambah atau Reset. Saat Ubah, password tidak diubah.");

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnResetPassword.setText("Reset Password");

        btnBersihkan.setText("Bersihkan");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Username", "Role", "NIM", "Kode Dosen"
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
                    .addComponent(lblId)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPassword)
                    .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRole)
                    .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNim)
                    .addComponent(cmbNim, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKodeDosen)
                    .addComponent(cmbKodeDosen, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPetunjuk)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTambah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnResetPassword)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBersihkan))
                    .addComponent(scrollData, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE)
                    .addComponent(lblStatus))
                .addGap(8, 8, 8))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(lblId)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblUsername)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblPassword)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pwdPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRole)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNim)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbNim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblKodeDosen)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbKodeDosen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblPetunjuk)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnResetPassword)
                    .addComponent(btnBersihkan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollData, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGap(8, 8, 8))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBersihkan;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnResetPassword;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox cmbKodeDosen;
    private javax.swing.JComboBox cmbNim;
    private javax.swing.JComboBox cmbRole;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblKodeDosen;
    private javax.swing.JLabel lblNim;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPetunjuk;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPasswordField pwdPassword;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
