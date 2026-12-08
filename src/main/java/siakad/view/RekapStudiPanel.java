package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import siakad.util.ComboItem;
import siakad.util.Session;
import siakad.viewmodel.RekapStudiViewModel;

public class RekapStudiPanel extends JPanel {

    private final RekapStudiViewModel vm = new RekapStudiViewModel();
    private final JComboBox<ComboItem> cmbMahasiswa = new JComboBox<>();
    private final JComboBox<ComboItem> cmbPeriode = new JComboBox<>();
    private final JButton btnTampilkan = new JButton("Tampilkan");
    private final DefaultTableModel tableModel = PanelKit.readOnlyModel("Tahun Ajaran", "Semester", "Kode MK",
            "Nama MK", "SKS", "Nilai");
    private final JTable tblNilai = new JTable(tableModel);
    private final JLabel lblIps = new JLabel("IPS: -");
    private final JLabel lblIpk = new JLabel("IPK: -");
    private final JLabel lblStatus = new JLabel(" ");

    public RekapStudiPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Mahasiswa:"));
        top.add(cmbMahasiswa);
        top.add(new JLabel("Periode:"));
        top.add(cmbPeriode);
        top.add(btnTampilkan);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(tblNilai), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel ip = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 4));
        ip.add(lblIps);
        ip.add(lblIpk);
        bottom.add(ip, BorderLayout.NORTH);
        bottom.add(lblStatus, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // admin memilih mahasiswa; mahasiswa hanya melihat dirinya (dari Session)
        if (Session.isMahasiswa()) {
            cmbMahasiswa.addItem(new ComboItem(Session.getNim(), Session.getNim()));
            cmbMahasiswa.setEnabled(false);
        } else {
            PanelKit.fill(cmbMahasiswa, vm.getMahasiswaOptions());
        }
        PanelKit.fill(cmbPeriode, vm.getPeriodeOptions());
        cmbPeriode.insertItemAt(new ComboItem("", "Semua periode"), 0);
        cmbPeriode.setSelectedIndex(0);

        vm.addPropertyChangeListener(evt -> {
            if ("rekap".equals(evt.getPropertyName())) refresh();
            else if ("message".equals(evt.getPropertyName())) PanelKit.showStatus(lblStatus, vm.getMessage(), vm.isError());
        });

        btnTampilkan.addActionListener(e ->
                vm.hitung(PanelKit.selectedId(cmbMahasiswa), PanelKit.selectedId(cmbPeriode)));
    }

    private void refresh() {
        tableModel.setRowCount(0);
        for (String[] r : vm.getNilai()) tableModel.addRow(r);
        lblIps.setText("IPS: " + String.format("%.2f", vm.getIps()));
        lblIpk.setText("IPK: " + String.format("%.2f", vm.getIpk()));
    }
}
