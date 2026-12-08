package siakad.view;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import siakad.viewmodel.PortalDosenViewModel;

public class PortalDosenPanel extends JPanel {

    private final PortalDosenViewModel vm = new PortalDosenViewModel();
    private final DefaultTableModel kelasModel = PanelKit.readOnlyModel("ID", "Kode MK", "Nama MK", "Kelas",
            "Hari", "Jam", "Ruang", "Terisi", "Kapasitas", "Periode");
    private final DefaultTableModel pesertaModel = PanelKit.readOnlyModel("NIM", "Nama", "Status", "Nilai");
    private final JTable tblKelas = new JTable(kelasModel);
    private final JTable tblPeserta = new JTable(pesertaModel);
    private final JLabel lblStatus = new JLabel(" ");

    public PortalDosenPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 8));
        JScrollPane spKelas = new JScrollPane(tblKelas);
        spKelas.setBorder(BorderFactory.createTitledBorder("Kelas yang diampu"));
        JScrollPane spPeserta = new JScrollPane(tblPeserta);
        spPeserta.setBorder(BorderFactory.createTitledBorder("Peserta kelas terpilih"));
        center.add(spKelas);
        center.add(spPeserta);
        add(center, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        tblKelas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        vm.addPropertyChangeListener(evt -> {
            String n = evt.getPropertyName();
            if ("items".equals(n)) {
                kelasModel.setRowCount(0);
                for (String[] r : vm.getKelas()) kelasModel.addRow(r);
            } else if ("peserta".equals(n)) {
                pesertaModel.setRowCount(0);
                for (String[] r : vm.getPeserta()) pesertaModel.addRow(r);
            } else if ("message".equals(n)) {
                PanelKit.showStatus(lblStatus, vm.getMessage(), vm.isError());
            }
        });

        tblKelas.getSelectionModel().addListSelectionListener(e -> {
            int row = tblKelas.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0) return;
            vm.loadPeserta(String.valueOf(kelasModel.getValueAt(row, 0)));
        });

        vm.load();
    }
}
