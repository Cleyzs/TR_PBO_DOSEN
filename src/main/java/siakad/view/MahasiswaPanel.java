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
import siakad.model.Mahasiswa;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.MahasiswaViewModel;

public class MahasiswaPanel extends JPanel {

    private final MahasiswaViewModel vm = new MahasiswaViewModel();
    private final JTextField txtNim = new JTextField(14);
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtTempatLahir = new JTextField(16);
    private final JTextField txtTglLahir = new JTextField(10);
    private final JTextField txtNik = new JTextField(18);
    private final JTextField txtNoKk = new JTextField(18);
    private final JTextField txtNoHp = new JTextField(14);
    private final JTextField txtEmail = new JTextField(24);
    private final JTextField txtNoRekening = new JTextField(16);
    private final JTextField txtBank = new JTextField(12);
    private final JComboBox<ComboItem> cmbProdi = new JComboBox<>();
    private final JComboBox<ComboItem> cmbDosenWali = new JComboBox<>();
    private final DefaultTableModel tableModel = PanelKit.readOnlyModel("NIM", "Nama", "Tempat Lahir",
            "Tgl Lahir", "NIK", "No KK", "No HP", "Email", "No Rekening", "Bank", "Prodi", "Dosen Wali");
    private final JTable tblData = new JTable(tableModel);
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");

    public MahasiswaPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridBagLayout());
        PanelKit.addRow(form, 0, "NIM", txtNim);
        PanelKit.addRow(form, 1, "Nama", txtNama);
        PanelKit.addRow(form, 2, "Tempat Lahir", txtTempatLahir);
        PanelKit.addRow(form, 3, "Tgl Lahir (yyyy-MM-dd)", txtTglLahir);
        PanelKit.addRow(form, 4, "NIK", txtNik);
        PanelKit.addRow(form, 5, "No KK", txtNoKk);
        PanelKit.addRow(form, 6, "No HP", txtNoHp);
        PanelKit.addRow(form, 7, "Email", txtEmail);
        PanelKit.addRow(form, 8, "No Rekening", txtNoRekening);
        PanelKit.addRow(form, 9, "Bank", txtBank);
        PanelKit.addRow(form, 10, "Program Studi", cmbProdi);
        PanelKit.addRow(form, 11, "Dosen Wali", cmbDosenWali);
        JPanel top = new JPanel(new BorderLayout());
        top.add(new JScrollPane(form), BorderLayout.CENTER);
        top.add(PanelKit.buttonBar(btnTambah, btnUbah, btnHapus, btnBersihkan), BorderLayout.SOUTH);
        top.setPreferredSize(new java.awt.Dimension(600, 330));
        add(top, BorderLayout.NORTH);

        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblData.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(new JScrollPane(tblData), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        PanelKit.fill(cmbProdi, vm.getProdiOptions());
        cmbProdi.insertItemAt(new ComboItem("", "(pilih program studi)"), 0);
        cmbProdi.setSelectedIndex(0);
        PanelKit.fill(cmbDosenWali, vm.getDosenWaliOptions());
        cmbDosenWali.insertItemAt(new ComboItem("", "(tanpa wali)"), 0);
        cmbDosenWali.setSelectedIndex(0);

        vm.addPropertyChangeListener(evt -> {
            if ("items".equals(evt.getPropertyName())) refreshTable();
            else if ("message".equals(evt.getPropertyName())) tampilkanPesan();
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            int row = tblData.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0 || row >= vm.getItems().size()) return;
            Mahasiswa m = vm.getItems().get(row);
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
        });

        btnTambah.addActionListener(e -> { if (vm.save(nim(), nama(), tempat(), tgl(), nik(), kk(), hp(), email(),
                rek(), bank(), prodi(), wali())) bersihkanForm(); });
        btnUbah.addActionListener(e -> vm.update(nim(), nama(), tempat(), tgl(), nik(), kk(), hp(), email(),
                rek(), bank(), prodi(), wali()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus mahasiswa yang dipilih?") && vm.delete(txtNim.getText())) {
                bersihkanForm();
            }
        });
        btnBersihkan.addActionListener(e -> bersihkanForm());

        vm.load();
    }

    private String nim() { return txtNim.getText(); }
    private String nama() { return txtNama.getText(); }
    private String tempat() { return txtTempatLahir.getText(); }
    private String tgl() { return txtTglLahir.getText(); }
    private String nik() { return txtNik.getText(); }
    private String kk() { return txtNoKk.getText(); }
    private String hp() { return txtNoHp.getText(); }
    private String email() { return txtEmail.getText(); }
    private String rek() { return txtNoRekening.getText(); }
    private String bank() { return txtBank.getText(); }
    private String prodi() { return PanelKit.selectedId(cmbProdi); }
    private String wali() { return PanelKit.selectedId(cmbDosenWali); }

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

    private void tampilkanPesan() { PanelKit.showStatus(lblStatus, vm.getMessage(), vm.isError()); }

    private void bersihkanForm() {
        tblData.clearSelection();
        for (JTextField t : new JTextField[]{txtNim, txtNama, txtTempatLahir, txtTglLahir, txtNik, txtNoKk,
            txtNoHp, txtEmail, txtNoRekening, txtBank}) t.setText("");
        cmbProdi.setSelectedIndex(0);
        cmbDosenWali.setSelectedIndex(0);
        txtNim.setEnabled(true);
    }
}
