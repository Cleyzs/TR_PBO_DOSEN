package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import siakad.model.KelasTersedia;
import siakad.model.KstRow;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;
import siakad.viewmodel.KstViewModel;

public class KstPanel extends JPanel {
    private final KstViewModel vm = new KstViewModel();

    private JComboBox<ComboItem> cmbMahasiswa;
    private JLabel lblMahasiswa;
    private JLabel lblPeriode;
    private JTable tblKelas;
    private DefaultTableModel kelasModel;
    private JTable tblKst;
    private DefaultTableModel kstModel;
    private JButton btnAmbil;
    private JButton btnBatalkan;
    private JLabel lblTotalSks;
    private JLabel lblStatus;

    public KstPanel() {
        initComponents();
        bindViewModel();
        vm.init();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel pnlTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        pnlTop.setBorder(BorderFactory.createTitledBorder("Kartu Studi Tetap (KST)"));

        pnlTop.add(new JLabel("Periode Aktif:"));
        lblPeriode = new JLabel("-");
        lblPeriode.setFont(lblPeriode.getFont().deriveFont(Font.BOLD));
        pnlTop.add(lblPeriode);

        pnlTop.add(new JLabel("  |  Mahasiswa:"));
        cmbMahasiswa = new JComboBox<>();
        lblMahasiswa = new JLabel("-");
        lblMahasiswa.setFont(lblMahasiswa.getFont().deriveFont(Font.BOLD));

        if ("mahasiswa".equalsIgnoreCase(Session.getRole())) {
            cmbMahasiswa.setVisible(false);
            lblMahasiswa.setText(Session.getNim() + " (" + Session.getUsername() + ")");
            pnlTop.add(lblMahasiswa);
        } else {
            lblMahasiswa.setVisible(false);
            pnlTop.add(cmbMahasiswa);
        }

        add(pnlTop, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel pnlKelas = new JPanel(new BorderLayout(6, 6));
        pnlKelas.setBorder(BorderFactory.createTitledBorder("Daftar Kelas Tersedia"));

        String[] colKelas = {
            "Kode MK", "Mata Kuliah", "SKS", "Kelas", "Dosen",
            "Hari", "Jam", "Ruang", "Kuota", "Terisi", "Sisa"
        };
        kelasModel = new DefaultTableModel(colKelas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKelas = new JTable(kelasModel);
        tblKelas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKelas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && row < vm.getKelasTersedia().size()) {
                    if (vm.getKelasTersedia().get(row).getSisa() <= 0) {
                        c.setForeground(Color.GRAY);
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });
        pnlKelas.add(new JScrollPane(tblKelas), BorderLayout.CENTER);

        JPanel pnlBtnKelas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnAmbil = new JButton("Ambil Kelas Terpilih");
        pnlBtnKelas.add(btnAmbil);
        pnlKelas.add(pnlBtnKelas, BorderLayout.SOUTH);

        JPanel pnlKst = new JPanel(new BorderLayout(6, 6));
        pnlKst.setBorder(BorderFactory.createTitledBorder("KST Mahasiswa Periode Ini"));

        String[] colKst = {
            "Kode MK", "Mata Kuliah", "SKS", "Kelas", "Dosen",
            "Hari", "Jam", "Status (B/U)", "Nilai"
        };
        kstModel = new DefaultTableModel(colKst, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKst = new JTable(kstModel);
        tblKst.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pnlKst.add(new JScrollPane(tblKst), BorderLayout.CENTER);

        JPanel pnlBtnKst = new JPanel(new BorderLayout());
        lblTotalSks = new JLabel("Total SKS: 0");
        lblTotalSks.setFont(lblTotalSks.getFont().deriveFont(Font.BOLD));
        btnBatalkan = new JButton("Batalkan KST Terpilih");
        pnlBtnKst.add(lblTotalSks, BorderLayout.WEST);
        pnlBtnKst.add(btnBatalkan, BorderLayout.EAST);
        pnlKst.add(pnlBtnKst, BorderLayout.SOUTH);

        pnlCenter.add(pnlKelas);
        pnlCenter.add(pnlKst);
        add(pnlCenter, BorderLayout.CENTER);

        lblStatus = new JLabel("Siap.");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(lblStatus, BorderLayout.SOUTH);

        cmbMahasiswa.addActionListener(e -> {
            ComboItem item = (ComboItem) cmbMahasiswa.getSelectedItem();
            if (item != null) {
                vm.setNim(item.getId());
            }
        });

        btnAmbil.addActionListener(e -> {
            int row = tblKelas.getSelectedRow();
            if (row < 0) {
                vm.tambah("");
                return;
            }
            int kelasId = vm.getKelasTersedia().get(row).getKelasId();
            vm.tambah(String.valueOf(kelasId));
        });

        btnBatalkan.addActionListener(e -> {
            int row = tblKst.getSelectedRow();
            if (row < 0) {
                vm.batalkan("");
                return;
            }
            if (DialogUtil.confirm(this, "Apakah Anda yakin ingin membatalkan mata kuliah ini dari KST?")) {
                int krsId = vm.getKstSaya().get(row).getKrsId();
                vm.batalkan(String.valueOf(krsId));
            }
        });
    }

    private void bindViewModel() {
        vm.addPropertyChangeListener(evt -> {
            switch (evt.getPropertyName()) {
                case "periode":
                    lblPeriode.setText(vm.getPeriodeLabel());
                    break;
                case "mahasiswaOptions":
                    cmbMahasiswa.removeAllItems();
                    for (ComboItem item : vm.getMahasiswaOptions()) {
                        cmbMahasiswa.addItem(item);
                    }
                    break;
                case "kelas":
                    refreshKelasTable();
                    break;
                case "kst":
                    refreshKstTable();
                    break;
                case "totalSks":
                    lblTotalSks.setText("Total SKS: " + vm.getTotalSks());
                    break;
                case "message":
                    lblStatus.setText(vm.getMessage());
                    lblStatus.setForeground(vm.isError() ? Color.RED : new Color(0, 128, 0));
                    break;
            }
        });
    }

    private void refreshKelasTable() {
        kelasModel.setRowCount(0);
        for (KelasTersedia k : vm.getKelasTersedia()) {
            kelasModel.addRow(new Object[]{
                k.getKodeMk(), k.getNamaMk(), k.getSks(), k.getHurufKelas(),
                k.getNamaDosen(), k.getHari(), k.getJam(), k.getKodeRuang(),
                k.getKapasitas(), k.getTerisi(), k.getSisa()
            });
        }
    }

    private void refreshKstTable() {
        kstModel.setRowCount(0);
        for (KstRow r : vm.getKstSaya()) {
            kstModel.addRow(new Object[]{
                r.getKodeMk(), r.getNamaMk(), r.getSks(), r.getHurufKelas(),
                r.getNamaDosen(), r.getHari(), r.getJam(),
                r.getStatusAmbil(), r.getNilaiHuruf()
            });
        }
    }
}