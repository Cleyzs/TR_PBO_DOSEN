package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.model.Mahasiswa;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.MahasiswaViewModel;

public class MahasiswaPanel extends javax.swing.JPanel {

    private final MahasiswaViewModel vm = new MahasiswaViewModel();
    private final DefaultTableModel tableModel;

    public MahasiswaPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"NIM", "Nama", "Tempat Lahir",
            "Tgl Lahir", "NIK", "No KK", "No HP", "Email", "No Rekening", "Bank", "Prodi",
            "Dosen Wali"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblData.setModel(tableModel);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tblData.getTableHeader().setReorderingAllowed(false);

        PanelKit.fill(cmbProdi, vm.getProdiOptions());
        cmbProdi.insertItemAt(new ComboItem("", "(pilih program studi)"), 0);
        cmbProdi.setSelectedIndex(0);
        PanelKit.fill(cmbDosenWali, vm.getDosenWaliOptions());
        cmbDosenWali.insertItemAt(new ComboItem("", "(tanpa wali)"), 0);
        cmbDosenWali.setSelectedIndex(0);

        vm.addPropertyChangeListener(evt -> {
            if ("items".equals(evt.getPropertyName())) {
                refreshTable();
            }
            if ("message".equals(evt.getPropertyName())) {
                tampilkanPesan();
            }
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        btnTambah.addActionListener(e -> {
            if (vm.save(nim(), nama(), tempat(), tgl(), nik(), kk(), hp(), email(),
                    rek(), bank(), prodi(), wali())) {
                bersihkanForm();
            }
        });
        btnUbah.addActionListener(e -> vm.update(nim(), nama(), tempat(), tgl(), nik(), kk(), hp(),
                email(), rek(), bank(), prodi(), wali()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus mahasiswa yang dipilih?")
                    && vm.delete(txtNim.getText())) {
                bersihkanForm();
            }
        });
        btnBersihkan.addActionListener(e -> bersihkanForm());

        vm.load();
    }

    private String nim() {
        return txtNim.getText();
    }

    private String nama() {
        return txtNama.getText();
    }

    private String tempat() {
        return txtTempatLahir.getText();
    }

    private String tgl() {
        return txtTglLahir.getText();
    }

    private String nik() {
        return txtNik.getText();
    }

    private String kk() {
        return txtNoKk.getText();
    }

    private String hp() {
        return txtNoHp.getText();
    }

    private String email() {
        return txtEmail.getText();
    }

    private String rek() {
        return txtNoRekening.getText();
    }

    private String bank() {
        return txtBank.getText();
    }

    private String prodi() {
        return PanelKit.selectedId(cmbProdi);
    }

    private String wali() {
        return PanelKit.selectedId(cmbDosenWali);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Mahasiswa m : vm.getItems()) {
            tableModel.addRow(new Object[]{m.getNim(), m.getNama(), PanelKit.nz(m.getTempatLahir()),
                m.getTglLahir() == null ? "" : m.getTglLahir().toString(), PanelKit.nz(m.getNik()),
                PanelKit.nz(m.getNoKk()), PanelKit.nz(m.getNoHp()), PanelKit.nz(m.getEmail()),
                PanelKit.nz(m.getNoRekening()), PanelKit.nz(m.getBank()), m.getNamaProdi(),
                PanelKit.nz(m.getNamaDosenWali())});
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblData.getSelectedRow();
        if (baris < 0 || baris >= vm.getItems().size()) {
            return;
        }
        Mahasiswa m = vm.getItems().get(baris);
        txtNim.setText(m.getNim());
        txtNama.setText(m.getNama());
        txtTempatLahir.setText(PanelKit.nz(m.getTempatLahir()));
        txtTglLahir.setText(m.getTglLahir() == null ? "" : m.getTglLahir().toString());
        txtNik.setText(PanelKit.nz(m.getNik()));
        txtNoKk.setText(PanelKit.nz(m.getNoKk()));
        txtNoHp.setText(PanelKit.nz(m.getNoHp()));
        txtEmail.setText(PanelKit.nz(m.getEmail()));
        txtNoRekening.setText(PanelKit.nz(m.getNoRekening()));
        txtBank.setText(PanelKit.nz(m.getBank()));
        PanelKit.selectById(cmbProdi, String.valueOf(m.getProdiId()));
        PanelKit.selectById(cmbDosenWali, m.getKodeDosenWali());
        txtNim.setEnabled(false);
    }

    private void bersihkanForm() {
        txtNim.setText("");
        txtNama.setText("");
        txtTempatLahir.setText("");
        txtTglLahir.setText("");
        txtNik.setText("");
        txtNoKk.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        txtNoRekening.setText("");
        txtBank.setText("");
        cmbProdi.setSelectedIndex(0);
        cmbDosenWali.setSelectedIndex(0);
        txtNim.setEnabled(true);
        tblData.clearSelection();
        txtNim.requestFocusInWindow();
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage() == null || vm.getMessage().isEmpty()
                ? " " : vm.getMessage());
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

        lblNim = new javax.swing.JLabel();
        txtNim = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblTempatLahir = new javax.swing.JLabel();
        txtTempatLahir = new javax.swing.JTextField();
        lblTglLahir = new javax.swing.JLabel();
        txtTglLahir = new javax.swing.JTextField();
        lblNik = new javax.swing.JLabel();
        txtNik = new javax.swing.JTextField();
        lblNoKk = new javax.swing.JLabel();
        txtNoKk = new javax.swing.JTextField();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblNoRekening = new javax.swing.JLabel();
        txtNoRekening = new javax.swing.JTextField();
        lblBank = new javax.swing.JLabel();
        txtBank = new javax.swing.JTextField();
        lblProdi = new javax.swing.JLabel();
        cmbProdi = new javax.swing.JComboBox();
        lblDosenWali = new javax.swing.JLabel();
        cmbDosenWali = new javax.swing.JComboBox();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnBersihkan = new javax.swing.JButton();
        scrollData = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        lblNim.setText("NIM");

        txtNim.setColumns(12);

        lblNama.setText("Nama");

        txtNama.setColumns(20);

        lblTempatLahir.setText("Tempat Lahir");

        txtTempatLahir.setColumns(16);

        lblTglLahir.setText("Tgl Lahir (yyyy-MM-dd)");

        txtTglLahir.setColumns(10);

        lblNik.setText("NIK");

        txtNik.setColumns(18);

        lblNoKk.setText("No KK");

        txtNoKk.setColumns(18);

        lblNoHp.setText("No HP");

        txtNoHp.setColumns(14);

        lblEmail.setText("Email");

        txtEmail.setColumns(20);

        lblNoRekening.setText("No Rekening");

        txtNoRekening.setColumns(16);

        lblBank.setText("Bank");

        txtBank.setColumns(12);

        lblProdi.setText("Program Studi");

        lblDosenWali.setText("Dosen Wali");

        btnTambah.setText("Tambah");

        btnUbah.setText("Ubah");

        btnHapus.setText("Hapus");

        btnBersihkan.setText("Bersihkan");

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "NIM", "Nama", "Tempat Lahir", "Tgl Lahir", "NIK", "No KK", "No HP", "Email", "No Rekening", "Bank", "Prodi", "Dosen Wali"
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
                    .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 780, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblNim)
                                .addComponent(txtNim, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblNama)
                                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblTempatLahir)
                                .addComponent(txtTempatLahir, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblTglLahir)
                                .addComponent(txtTglLahir, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblNik)
                                .addComponent(txtNik, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblNoKk)
                                .addComponent(txtNoKk, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblNoHp)
                                .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblEmail)
                                .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblNoRekening)
                                .addComponent(txtNoRekening, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblBank)
                                .addComponent(txtBank, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblProdi)
                                .addComponent(cmbProdi, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblDosenWali)
                                .addComponent(cmbDosenWali, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)))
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNim)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblNama)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblTempatLahir)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTempatLahir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblTglLahir)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTglLahir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblNik)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblNoKk)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNoKk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNoHp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblEmail)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblNoRekening)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNoRekening, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblBank)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBank, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblProdi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbProdi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDosenWali)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbDosenWali, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambah)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnBersihkan))
                .addGap(99, 99, 99)
                .addComponent(scrollData, javax.swing.GroupLayout.PREFERRED_SIZE, 190, Short.MAX_VALUE)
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
    private javax.swing.JComboBox cmbDosenWali;
    private javax.swing.JComboBox cmbProdi;
    private javax.swing.JLabel lblBank;
    private javax.swing.JLabel lblDosenWali;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNik;
    private javax.swing.JLabel lblNim;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblNoKk;
    private javax.swing.JLabel lblNoRekening;
    private javax.swing.JLabel lblProdi;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTempatLahir;
    private javax.swing.JLabel lblTglLahir;
    private javax.swing.JScrollPane scrollData;
    private javax.swing.JTable tblData;
    private javax.swing.JTextField txtBank;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNik;
    private javax.swing.JTextField txtNim;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JTextField txtNoKk;
    private javax.swing.JTextField txtNoRekening;
    private javax.swing.JTextField txtTempatLahir;
    private javax.swing.JTextField txtTglLahir;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
