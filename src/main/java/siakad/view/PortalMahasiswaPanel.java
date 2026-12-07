package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.viewmodel.PortalMahasiswaViewModel;

/**
 * Portal Mahasiswa: melihat KST, daftar tugas, dan nilai, serta
 * mengumpulkan tugas.
 *
 * Semua data diambil berdasarkan NIM yang login (Session.getNim()),
 * bukan dari input pengguna.
 */
public class PortalMahasiswaPanel extends JPanel {

    private final PortalMahasiswaViewModel vm = new PortalMahasiswaViewModel();

    private final DefaultTableModel modelKst;
    private final DefaultTableModel modelTugas;
    private final DefaultTableModel modelNilai;
    private final JTable tblKst;
    private final JTable tblTugas;
    private final JTable tblNilai;

    private final JTextField txtIdTugas = new JTextField(6);
    private final JTextArea txaJawaban = new JTextArea(4, 40);
    private final JButton btnKumpulkan = new JButton("Kumpulkan");
    private final JLabel lblStatus = new JLabel(" ");

    public PortalMahasiswaPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modelKst = modelTetap(new Object[]{"Tahun", "Smt", "Kode MK", "Mata Kuliah", "SKS",
            "Kelas", "Dosen", "Hari", "Jam", "Ruang", "Nilai"});
        modelTugas = modelTetap(new Object[]{"ID", "Kode MK", "Mata Kuliah", "Judul",
            "Batas Kumpul", "Status", "Nilai"});
        modelNilai = modelTetap(new Object[]{"Tahun", "Smt", "Kode MK", "Mata Kuliah",
            "SKS", "Nilai"});

        tblKst = tabel(modelKst);
        tblTugas = tabel(modelTugas);
        tblNilai = tabel(modelNilai);

        JTabbedPane tabPortal = new JTabbedPane();
        tabPortal.addTab("KST", new JScrollPane(tblKst));
        tabPortal.addTab("Tugas", buatTabTugas());
        tabPortal.addTab("Nilai", new JScrollPane(tblNilai));

        add(tabPortal, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        tblTugas.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int baris = tblTugas.getSelectedRow();
            if (baris >= 0 && baris < modelTugas.getRowCount()) {
                txtIdTugas.setText(String.valueOf(modelTugas.getValueAt(baris, 0)));
            }
        });

        vm.addPropertyChangeListener(evt -> {
            if ("kst".equals(evt.getPropertyName())) {
                refreshKst();
            }
            if ("tugas".equals(evt.getPropertyName())) {
                refreshTugas();
            }
            if ("message".equals(evt.getPropertyName())) {
                tampilkanPesan();
            }
        });

        vm.loadKst();
        vm.loadTugas();
    }

    private JPanel buatTabTugas() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        panel.add(new JScrollPane(tblTugas), BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new GridBagLayout());
        panelBawah.setBorder(BorderFactory.createTitledBorder("Kumpulkan Tugas"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        txtIdTugas.setEditable(false);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelBawah.add(new JLabel("ID Tugas"), gbc);
        gbc.gridx = 1;
        panelBawah.add(txtIdTugas, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelBawah.add(new JLabel("Jawaban"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txaJawaban.setLineWrap(true);
        txaJawaban.setWrapStyleWord(true);
        txaJawaban.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        panelBawah.add(new JScrollPane(txaJawaban), gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTombol.add(btnKumpulkan);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panelBawah.add(panelTombol, gbc);

        btnKumpulkan.addActionListener(e ->
                vm.kumpulkan(txtIdTugas.getText(), txaJawaban.getText()));

        panel.add(panelBawah, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableModel modelTetap(Object[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable tabel(DefaultTableModel model) {
        JTable tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setAutoCreateRowSorter(true);
        return tabel;
    }

    private void refreshKst() {
        modelKst.setRowCount(0);
        modelNilai.setRowCount(0);
        for (String[] baris : vm.getKst()) {
            modelKst.addRow(baris);
            // tab Nilai memakai data yang sama: Tahun, Semester, Kode MK, Nama MK, SKS, Nilai
            modelNilai.addRow(new Object[]{baris[0], baris[1], baris[2], baris[3], baris[4], baris[10]});
        }
    }

    private void refreshTugas() {
        modelTugas.setRowCount(0);
        for (String[] baris : vm.getTugas()) {
            modelTugas.addRow(baris);
        }
    }

    private void tampilkanPesan() {
        lblStatus.setText(vm.getMessage());
        lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
    }
}
