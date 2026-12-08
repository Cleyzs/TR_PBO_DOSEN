package siakad.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.util.ComboItem;
import siakad.viewmodel.NilaiViewModel;

public class PenilaianPanel extends JPanel {

    private final NilaiViewModel vm = new NilaiViewModel();
    private final JComboBox<ComboItem> cmbKelas = new JComboBox<>();
    private final JComboBox<ComboItem> cmbNilai = new JComboBox<>();
    private final DefaultTableModel tableModel = PanelKit.readOnlyModel("KRS ID", "NIM", "Nama", "Status", "Nilai");
    private final JTable tblPeserta = new JTable(tableModel);
    private final JButton btnSimpanNilai = new JButton("Simpan Nilai");
    private final JLabel lblStatus = new JLabel(" ");
    private boolean memuatKelas = false;

    public PenilaianPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Kelas:"));
        top.add(cmbKelas);
        add(top, BorderLayout.NORTH);

        tblPeserta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tblPeserta), BorderLayout.CENTER);
        // kolom krsId disembunyikan dari tampilan, datanya tetap ada di model tabel
        tblPeserta.removeColumn(tblPeserta.getColumnModel().getColumn(0));

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Nilai:"));
        bar.add(cmbNilai);
        bar.add(btnSimpanNilai);
        bottom.add(bar, BorderLayout.NORTH);
        bottom.add(lblStatus, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        PanelKit.fill(cmbNilai, vm.getSkalaOptions());

        vm.addPropertyChangeListener(evt -> {
            String n = evt.getPropertyName();
            if ("kelas".equals(n)) refreshKelas();
            else if ("items".equals(n)) refreshTable();
            else if ("message".equals(n)) PanelKit.showStatus(lblStatus, vm.getMessage(), vm.isError());
        });

        cmbKelas.addActionListener(e -> {
            if (!memuatKelas) vm.loadPeserta(PanelKit.selectedId(cmbKelas));
        });

        btnSimpanNilai.addActionListener(e -> {
            int row = tblPeserta.getSelectedRow();
            String krsId = row < 0 ? "" : String.valueOf(tableModel.getValueAt(tblPeserta.convertRowIndexToModel(row), 0));
            vm.simpanNilai(krsId, PanelKit.selectedId(cmbKelas), PanelKit.selectedId(cmbNilai));
        });

        vm.loadKelas();
    }

    private void refreshKelas() {
        memuatKelas = true;
        PanelKit.fill(cmbKelas, vm.getKelasOptions());
        memuatKelas = false;
        vm.loadPeserta(PanelKit.selectedId(cmbKelas));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (String[] r : vm.getPeserta()) tableModel.addRow(r);
    }
}
