package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import siakad.model.Kelas;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.viewmodel.KelasViewModel;

public class JadwalPanel extends JPanel {

    private final KelasViewModel vm = new KelasViewModel();
    private final JComboBox<ComboItem> cmbMk = new JComboBox<>();
    private final JComboBox<ComboItem> cmbPeriode = new JComboBox<>();
    private final JComboBox<ComboItem> cmbDosen = new JComboBox<>();
    private final JComboBox<ComboItem> cmbRuang = new JComboBox<>();
    private final JTextField txtHurufKelas = new JTextField(3);
    private final JComboBox<String> cmbHari =
            new JComboBox<>(new String[]{"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"});
    private final JTextField txtJamMulai = new JTextField(6);
    private final JTextField txtJamSelesai = new JTextField(6);
    private final JTextField txtKapasitas = new JTextField(5);
    private final JTextField txtJmlPertemuan = new JTextField("16", 5);
    private final JComboBox<ComboItem> cmbFilterPeriode = new JComboBox<>();
    private final DefaultTableModel tableModel = PanelKit.readOnlyModel("ID", "Kode MK", "Nama MK", "Kelas",
            "Periode", "Dosen", "Ruang", "Hari", "Jam", "Kapasitas", "Pertemuan");
    private final JTable tblData = new JTable(tableModel);
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersihkan = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel(" ");
    private String selectedKelasId = "";
    private boolean memuatFilter = false;

    public JadwalPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridBagLayout());
        PanelKit.addRow(form, 0, "Mata Kuliah", cmbMk);
        PanelKit.addRow(form, 1, "Periode", cmbPeriode);
        PanelKit.addRow(form, 2, "Dosen", cmbDosen);
        PanelKit.addRow(form, 3, "Ruang", cmbRuang);
        PanelKit.addRow(form, 4, "Huruf Kelas", txtHurufKelas);
        PanelKit.addRow(form, 5, "Hari", cmbHari);
        PanelKit.addRow(form, 6, "Jam Mulai (HH:mm)", txtJamMulai);
        PanelKit.addRow(form, 7, "Jam Selesai (HH:mm)", txtJamSelesai);
        PanelKit.addRow(form, 8, "Kapasitas", txtKapasitas);
        PanelKit.addRow(form, 9, "Jumlah Pertemuan", txtJmlPertemuan);
        JPanel top = new JPanel(new BorderLayout());
        top.add(new JScrollPane(form), BorderLayout.CENTER);
        top.add(PanelKit.buttonBar(btnTambah, btnUbah, btnHapus, btnBersihkan), BorderLayout.SOUTH);
        top.setPreferredSize(new java.awt.Dimension(600, 330));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Filter periode:"));
        filter.add(cmbFilterPeriode);
        JPanel center = new JPanel(new BorderLayout());
        center.add(filter, BorderLayout.NORTH);
        tblData.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        center.add(new JScrollPane(tblData), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        muatCombo();

        vm.addPropertyChangeListener(evt -> {
            if ("items".equals(evt.getPropertyName())) refreshTable();
            else if ("message".equals(evt.getPropertyName())) tampilkanPesan();
        });

        cmbFilterPeriode.addActionListener(e -> {
            if (!memuatFilter) vm.loadByPeriode(PanelKit.selectedId(cmbFilterPeriode));
        });

        tblData.getSelectionModel().addListSelectionListener(e -> {
            int row = tblData.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0 || row >= vm.getItems().size()) return;
            Kelas k = vm.getItems().get(row);
            selectedKelasId = String.valueOf(k.getKelasId());
            PanelKit.selectById(cmbMk, k.getKodeMk());
            PanelKit.selectById(cmbPeriode, String.valueOf(k.getPeriodeId()));
            PanelKit.selectById(cmbDosen, k.getKodeDosen());
            PanelKit.selectById(cmbRuang, k.getKodeRuang());
            txtHurufKelas.setText(k.getHurufKelas());
            cmbHari.setSelectedItem(k.getHari());
            txtJamMulai.setText(k.getJamMulai().toString());
            txtJamSelesai.setText(k.getJamSelesai().toString());
            txtKapasitas.setText(String.valueOf(k.getKapasitas()));
            txtJmlPertemuan.setText(String.valueOf(k.getJmlPertemuan()));
        });

        btnTambah.addActionListener(e -> {
            if (vm.save(id(cmbMk), txtHurufKelas.getText(), id(cmbPeriode), id(cmbDosen), id(cmbRuang),
                    (String) cmbHari.getSelectedItem(), txtJamMulai.getText(), txtJamSelesai.getText(),
                    txtKapasitas.getText(), txtJmlPertemuan.getText())) bersihkanForm();
        });
        btnUbah.addActionListener(e -> vm.update(selectedKelasId, id(cmbMk), txtHurufKelas.getText(),
                id(cmbPeriode), id(cmbDosen), id(cmbRuang), (String) cmbHari.getSelectedItem(),
                txtJamMulai.getText(), txtJamSelesai.getText(), txtKapasitas.getText(),
                txtJmlPertemuan.getText()));
        btnHapus.addActionListener(e -> {
            if (DialogUtil.confirm(this, "Hapus kelas yang dipilih?") && vm.delete(selectedKelasId)) {
                bersihkanForm();
            }
        });
        btnBersihkan.addActionListener(e -> bersihkanForm());

        vm.load();
    }

    private String id(JComboBox<ComboItem> c) { return PanelKit.selectedId(c); }

    private void muatCombo() {
        PanelKit.fill(cmbMk, vm.getMkOptions());
        PanelKit.fill(cmbDosen, vm.getDosenOptions());
        PanelKit.fill(cmbRuang, vm.getRuangOptions());
        cmbRuang.insertItemAt(new ComboItem("", "(tanpa ruang)"), 0);
        cmbRuang.setSelectedIndex(0);
        PanelKit.fill(cmbPeriode, vm.getPeriodeOptions());
        pilihPeriodeAktif();

        memuatFilter = true;
        PanelKit.fill(cmbFilterPeriode, vm.getPeriodeOptions());
        cmbFilterPeriode.insertItemAt(new ComboItem("", "Semua periode"), 0);
        cmbFilterPeriode.setSelectedIndex(0);
        memuatFilter = false;
    }

    private void pilihPeriodeAktif() {
        for (int i = 0; i < cmbPeriode.getItemCount(); i++) {
            if (cmbPeriode.getItemAt(i).getLabel().contains("(aktif)")) { cmbPeriode.setSelectedIndex(i); return; }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Kelas k : vm.getItems()) {
            tableModel.addRow(new Object[]{k.getKelasId(), k.getKodeMk(), k.getNamaMk(), k.getHurufKelas(),
                k.getTahunAjaran() + "/" + k.getSemester(), k.getNamaDosen(), PanelKit.nz(k.getKodeRuang()),
                k.getHari(), k.getJamMulai() + "-" + k.getJamSelesai(), k.getKapasitas(), k.getJmlPertemuan()});
        }
    }

    private void tampilkanPesan() { PanelKit.showStatus(lblStatus, vm.getMessage(), vm.isError()); }

    private void bersihkanForm() {
        tblData.clearSelection();
        selectedKelasId = "";
        txtHurufKelas.setText("");
        txtJamMulai.setText("");
        txtJamSelesai.setText("");
        txtKapasitas.setText("");
        txtJmlPertemuan.setText("16");
        cmbHari.setSelectedIndex(0);
        cmbRuang.setSelectedIndex(0);
        pilihPeriodeAktif();
    }
}
