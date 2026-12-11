package siakad.view;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import siakad.util.Session;
import siakad.util.UiTheme;

public class MainFrame extends javax.swing.JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Supplier<javax.swing.JPanel>> menuMap = new LinkedHashMap<>();

    public MainFrame() {
        UiTheme.installDefaults();
        initComponents();

        setTitle("SIAKAD - " + Session.getUsername() + " (" + Session.getRole() + ")");
        setSize(1024, 680);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(UiTheme.BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contentPanel.add(buatBeranda(), "beranda");

        isiMenuSesuaiRole();
        isiPanelMenu();

        cardLayout.show(contentPanel, "beranda");
    }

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

    private void isiPanelMenu() {
        panelMenu.setBackground(UiTheme.HEADER_BG);
        panelMenu.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        panelMenu.setPreferredSize(new Dimension(190, 0));

        JLabel lblJudul = new JLabel("  SIAKAD");
        lblJudul.setForeground(java.awt.Color.WHITE);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 16f));
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);
        panelMenu.add(lblJudul);
        panelMenu.add(Box.createVerticalStrut(18));

        for (String nama : menuMap.keySet()) {
            JButton btnMenu = new JButton(nama);
            UiTheme.sidebarButton(btnMenu);
            btnMenu.setAlignmentX(LEFT_ALIGNMENT);
            btnMenu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            btnMenu.addActionListener(e -> tampilkan(nama));
            panelMenu.add(btnMenu);
            panelMenu.add(Box.createVerticalStrut(2));
        }

        panelMenu.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("Logout");
        UiTheme.sidebarButton(btnLogout);
        btnLogout.setForeground(new java.awt.Color(0xFCA5A5));
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.addActionListener(e -> logout());
        panelMenu.add(btnLogout);
    }

    private void tampilkan(String nama) {
        Supplier<javax.swing.JPanel> supplier = menuMap.get(nama);
        if (supplier == null) {
            cardLayout.show(contentPanel, "beranda");
            return;
        }
        // Panel dibuat ulang setiap kali menunya dibuka supaya data selalu
        // segar dari database (mis. fakultas baru langsung muncul di combo
        // Prodi tanpa perlu restart aplikasi).
        for (java.awt.Component c : contentPanel.getComponents()) {
            if (nama.equals(c.getName())) {
                contentPanel.remove(c);
                break;
            }
        }
        javax.swing.JPanel panel = supplier.get();
        panel.setName(nama);
        UiTheme.applyTheme(panel);
        contentPanel.add(panel, nama);
        cardLayout.show(contentPanel, nama);
    }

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
