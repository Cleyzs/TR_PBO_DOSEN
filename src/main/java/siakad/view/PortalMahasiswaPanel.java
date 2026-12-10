package siakad.view;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siakad.viewmodel.PortalMahasiswaViewModel;

public class PortalMahasiswaPanel extends javax.swing.JPanel {

    private final PortalMahasiswaViewModel vm = new PortalMahasiswaViewModel();

    private DefaultTableModel modelKst;
    private DefaultTableModel modelTugas;
    private DefaultTableModel modelNilai;

    public PortalMahasiswaPanel() {
        initComponents();

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modelKst = modelTetap(new Object[]{"Tahun", "Smt", "Kode MK", "Mata Kuliah", "SKS",
            "Kelas", "Dosen", "Hari", "Jam", "Ruang", "Nilai"});
        modelTugas = modelTetap(new Object[]{"ID", "Kode MK", "Mata Kuliah", "Judul",
            "Batas Kumpul", "Status", "Nilai"});
        modelNilai = modelTetap(new Object[]{"Tahun", "Smt", "Kode MK", "Mata Kuliah",
            "SKS", "Nilai"});

        siapkanTabel(tblKst, modelKst);
        siapkanTabel(tblTugas, modelTugas);
        siapkanTabel(tblNilai, modelNilai);

        tblTugas.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int baris = tblTugas.getSelectedRow();
            if (baris >= 0 && baris < modelTugas.getRowCount()) {
                txtIdTugas.setText(String.valueOf(modelTugas.getValueAt(baris, 0)));
            }
        });

        btnKumpulkan.addActionListener(e ->
                vm.kumpulkan(txtIdTugas.getText(), txaJawaban.getText()));

        tblTugas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tblTugas.getSelectedRow();
                if (baris >= 0 && baris < modelTugas.getRowCount()) {
                    Object id = modelTugas.getValueAt(baris, 0);
                    txtIdTugas.setText(id == null ? "" : id.toString());
                }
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

    private DefaultTableModel modelTetap(Object[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void siapkanTabel(JTable tabel, DefaultTableModel model) {
        tabel.setModel(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setAutoCreateRowSorter(true);
    }

    private void refreshKst() {
        modelKst.setRowCount(0);
        modelNilai.setRowCount(0);
        for (String[] baris : vm.getKst()) {
            modelKst.addRow(baris);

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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabPortal = new javax.swing.JTabbedPane();
        panelKst = new javax.swing.JPanel();
        scrollKst = new javax.swing.JScrollPane();
        tblKst = new javax.swing.JTable();
        panelTugas = new javax.swing.JPanel();
        scrollTugas = new javax.swing.JScrollPane();
        tblTugas = new javax.swing.JTable();
        lblIdTugas = new javax.swing.JLabel();
        txtIdTugas = new javax.swing.JTextField();
        lblJawaban = new javax.swing.JLabel();
        scrollJawaban = new javax.swing.JScrollPane();
        txaJawaban = new javax.swing.JTextArea();
        btnKumpulkan = new javax.swing.JButton();
        panelNilai = new javax.swing.JPanel();
        scrollNilai = new javax.swing.JScrollPane();
        tblNilai = new javax.swing.JTable();
        lblStatus = new javax.swing.JLabel();

        tblKst.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tahun", "Smt", "Kode MK", "Mata Kuliah", "SKS", "Kelas", "Dosen", "Hari", "Jam", "Ruang", "Nilai"
            }
        ));
        scrollKst.setViewportView(tblKst);

        javax.swing.GroupLayout panelKstLayout = new javax.swing.GroupLayout(panelKst);
        panelKst.setLayout(panelKstLayout);
        panelKstLayout.setHorizontalGroup(
            panelKstLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollKst, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelKstLayout.setVerticalGroup(
            panelKstLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollKst, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        tabPortal.addTab("KST", panelKst);

        tblTugas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Kode MK", "Mata Kuliah", "Judul", "Batas Kumpul", "Status", "Nilai"
            }
        ));
        scrollTugas.setViewportView(tblTugas);

        lblIdTugas.setText("ID Tugas");

        txtIdTugas.setEditable(false);
        txtIdTugas.setColumns(6);

        lblJawaban.setText("Jawaban");

        txaJawaban.setColumns(40);
        txaJawaban.setLineWrap(true);
        txaJawaban.setRows(4);
        txaJawaban.setWrapStyleWord(true);
        scrollJawaban.setViewportView(txaJawaban);

        btnKumpulkan.setText("Kumpulkan");

        javax.swing.GroupLayout panelTugasLayout = new javax.swing.GroupLayout(panelTugas);
        panelTugas.setLayout(panelTugasLayout);
        panelTugasLayout.setHorizontalGroup(
            panelTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTugasLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTugas, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE)
                    .addComponent(lblIdTugas)
                    .addComponent(txtIdTugas, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblJawaban)
                    .addComponent(scrollJawaban, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE)
                    .addComponent(btnKumpulkan))
                .addGap(10, 10, 10))
        );
        panelTugasLayout.setVerticalGroup(
            panelTugasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTugasLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(scrollTugas, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblIdTugas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtIdTugas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblJawaban)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollJawaban, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnKumpulkan)
                .addGap(10, 10, 10))
        );

        tabPortal.addTab("Tugas", panelTugas);

        tblNilai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tahun", "Smt", "Kode MK", "Mata Kuliah", "SKS", "Nilai"
            }
        ));
        scrollNilai.setViewportView(tblNilai);

        javax.swing.GroupLayout panelNilaiLayout = new javax.swing.GroupLayout(panelNilai);
        panelNilai.setLayout(panelNilaiLayout);
        panelNilaiLayout.setHorizontalGroup(
            panelNilaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollNilai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelNilaiLayout.setVerticalGroup(
            panelNilaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(scrollNilai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        tabPortal.addTab("Nilai", panelNilai);

        lblStatus.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tabPortal, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
                    .addComponent(lblStatus))
                .addGap(8, 8, 8))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(tabPortal, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addGap(8, 8, 8))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKumpulkan;
    private javax.swing.JLabel lblIdTugas;
    private javax.swing.JLabel lblJawaban;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel panelKst;
    private javax.swing.JPanel panelNilai;
    private javax.swing.JPanel panelTugas;
    private javax.swing.JScrollPane scrollJawaban;
    private javax.swing.JScrollPane scrollKst;
    private javax.swing.JScrollPane scrollNilai;
    private javax.swing.JScrollPane scrollTugas;
    private javax.swing.JTabbedPane tabPortal;
    private javax.swing.JTable tblKst;
    private javax.swing.JTable tblNilai;
    private javax.swing.JTable tblTugas;
    private javax.swing.JTextArea txaJawaban;
    private javax.swing.JTextField txtIdTugas;
    // End of variables declaration//GEN-END:variables

    @Override
    public void addNotify() {
        super.addNotify();
        siakad.util.UiTheme.applyTheme(this);
    }
}
