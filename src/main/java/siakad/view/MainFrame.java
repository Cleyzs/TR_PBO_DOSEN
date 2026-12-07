package siakad.view;

import java.awt.BorderLayout;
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
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import siakad.util.Session;

/**
 * Jendela utama setelah login.
 *
 * Bagian kiri berisi menu sesuai role, bagian tengah memakai CardLayout
 * untuk menampilkan satu Panel pada satu waktu. Panel baru dibuat saat
 * menunya pertama kali diklik, jadi pembukaan aplikasi tetap ringan.
 */
public class MainFrame extends JFrame {

    private final JPanel contentPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final Map<String, Supplier<JPanel>> menuMap = new LinkedHashMap<>();
    private final Set<String> opened = new LinkedHashSet<>();

    public MainFrame() {
        setTitle("SIAKAD - " + Session.getUsername() + " (" + Session.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 680);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        isiMenuSesuaiRole();

        contentPanel.setLayout(cardLayout);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contentPanel.add(buatBeranda(), "beranda");

        add(buatPanelMenu(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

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

    /** Membuat panel menu di sebelah kiri, termasuk tombol Logout. */
    private JPanel buatPanelMenu() {
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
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

        return panelMenu;
    }

    /** Menampilkan panel menu; panel dibuat sekali saja lalu dipakai ulang. */
    private void tampilkan(String nama) {
        if (!opened.contains(nama)) {
            Supplier<JPanel> supplier = menuMap.get(nama);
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

    private JPanel buatBeranda() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel lblInfo = new JLabel("Silakan pilih menu di sebelah kiri.", SwingConstants.CENTER);
        panel.add(lblInfo, BorderLayout.CENTER);
        return panel;
    }
}
