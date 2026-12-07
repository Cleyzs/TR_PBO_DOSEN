package siakad.view;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import siakad.util.Session;

/**
 * Jendela utama setelah login.
 *
 * Komponen dasar (panel menu dan panel isi) dibuat lewat Form Editor.
 * Menu dan isi Panel ditambahkan lewat kode karena jumlahnya bergantung
 * pada role yang sedang login.
 */
public class MainFrame extends javax.swing.JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Supplier<javax.swing.JPanel>> menuMap = new LinkedHashMap<>();
    private final Set<String> opened = new LinkedHashSet<>();

    /**
     * Creates new form MainFrame
     */
    public MainFrame() {
        initComponents();

        setTitle("SIAKAD - " + Session.getUsername() + " (" + Session.getRole() + ")");
        setSize(1024, 680);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        contentPanel.setLayout(cardLayout);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contentPanel.add(buatBeranda(), "beranda");

        isiMenuSesuaiRole();
        isiPanelMenu();

        cardLayout.show(contentPanel, "beranda");
    }

    /** Mengisi menu sesuai role yang sedang login. */
    private void isiMenuSesuaiRole() {
        if (Session.isAdmin()) {
            menuMap.put("Fakultas", FakultasPanel::new);
            menuMap.put("Prodi", ProdiPanel::new);
            menuMap.put("Periode", PeriodePanel::new);
            menuMap.put("Ruang", RuangPanel::new);
            menuMap.put("Akun", UserPanel::new);
            menuMap.put("Mahasiswa", MahasiswaPanel::new);
            menuMap.put("Dosen", DosenPanel::new);
            menuMap.put("Mata Kuliah", MataKuliahPanel::new);
            menuMap.put("Jadwal Kuliah", JadwalPanel::new);
            menuMap.put("KST", KstPanel::new);
            menuMap.put("Tugas", TugasPanel::new);
            menuMap.put("Penilaian", PenilaianPanel::new);
            menuMap.put("Rekap Studi", RekapStudiPanel::new);
        } else if (Session.isDosen()) {
            menuMap.put("Portal Dosen", PortalDosenPanel::new);
            menuMap.put("Tugas", TugasPanel::new);
            menuMap.put("Penilaian", PenilaianPanel::new);
        } else if (Session.isMahasiswa()) {
            menuMap.put("Portal Mahasiswa", PortalMahasiswaPanel::new);
            menuMap.put("KST", KstPanel::new);
        }
    }

    /** Mengisi panel menu di sebelah kiri, termasuk tombol Logout. */
    private void isiPanelMenu() {
        panelMenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelMenu.setPreferredSize(new Dimension(190, 0));

        JLabel lblJudul = new JLabel("Menu");
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 14f));
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);
        panelMenu.add(lblJudul);
        panelMenu.add(Box.createVerticalStrut(10));

        for (String nama : menuMap.keySet()) {
            JButton btnMenu = new JButton(nama);
            btnMenu.setAlignmentX(LEFT_ALIGNMENT);
            btnMenu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            btnMenu.addActionListener(e -> tampilkan(nama));
            panelMenu.add(btnMenu);
            panelMenu.add(Box.createVerticalStrut(4));
        }

        panelMenu.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Logout");
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnLogout.addActionListener(e -> logout());
        panelMenu.add(btnLogout);
    }

    /** Menampilkan panel menu; panel dibuat sekali saja lalu dipakai ulang. */
    private void tampilkan(String nama) {
        if (!opened.contains(nama)) {
            Supplier<javax.swing.JPanel> supplier = menuMap.get(nama);
            if (supplier == null) {
                return;
            }
            contentPanel.add(supplier.get(), nama);
            opened.add(nama);
        }
        cardLayout.show(contentPanel, nama);
    }

    /** Keluar dari akun, tutup jendela, lalu kembali ke halaman login. */
    private void logout() {
        Session.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private javax.swing.JPanel buatBeranda() {
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout());
        JLabel lblInfo = new JLabel("Silakan pilih menu di sebelah kiri.", SwingConstants.CENTER);
        panel.add(lblInfo, java.awt.BorderLayout.CENTER);
        return panel;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelMenu = new javax.swing.JPanel();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelMenu.setLayout(new javax.swing.BoxLayout(panelMenu, javax.swing.BoxLayout.Y_AXIS));

        contentPanel.setLayout(new java.awt.CardLayout());

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(panelMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 834, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelMenu, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
            .addComponent(contentPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentPanel;
    private javax.swing.JPanel panelMenu;
    // End of variables declaration//GEN-END:variables
}
