package siakad.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import siakad.util.Session;

/**
 * Jendela login.
 *
 * CATATAN PENTING: pada langkah A1 ini LoginFrame masih KERANGKA.
 * Komponennya sudah ada, tetapi belum memeriksa password ke tabel users.
 * Untuk sementara, memilih role lalu menekan Login langsung membuka
 * MainFrame dengan data contoh, supaya anggota B dan C bisa melihat menu
 * dan stub panel. Autentikasi sebenarnya (UserDAO + PasswordUtil)
 * dikerjakan pada langkah A2.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField pwdPassword = new JPasswordField(18);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"admin", "dosen", "mahasiswa"});
    private final JButton btnLogin = new JButton("Login");
    private final JLabel lblPesan = new JLabel(" ");

    public LoginFrame() {
        setTitle("SIAKAD - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblJudul = new JLabel("SIAKAD");
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, 20f));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 4, 14, 4);
        panelForm.add(lblJudul, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(4, 4, 4, 4);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panelForm.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panelForm.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        panelForm.add(pwdPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panelForm.add(new JLabel("Masuk sebagai"), gbc);
        gbc.gridx = 1;
        panelForm.add(cmbRole, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(14, 4, 4, 4);
        panelForm.add(btnLogin, gbc);

        JLabel lblCatatan = new JLabel(
                "<html><center>Login sementara untuk A1: pilih role lalu tekan Login.<br>"
                + "Username dan password belum diperiksa (dikerjakan di A2).</center></html>",
                SwingConstants.CENTER);
        lblCatatan.setForeground(new Color(0x666666));

        lblPesan.setHorizontalAlignment(SwingConstants.CENTER);
        lblPesan.setForeground(Color.RED);
        lblPesan.setPreferredSize(new Dimension(300, 20));

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));
        panelBawah.add(lblPesan, BorderLayout.NORTH);
        panelBawah.add(lblCatatan, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(panelForm, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> cobaLogin());
        pwdPassword.addActionListener(e -> cobaLogin());
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setLocationRelativeTo(null);
    }

    /** Login sementara: belum memeriksa ke database. Diganti pada A2. */
    private void cobaLogin() {
        String role = (String) cmbRole.getSelectedItem();
        int userId = 1;
        String username = "admin";
        String nim = null;
        String kodeDosen = null;

        if ("dosen".equals(role)) {
            username = "dosen1";
            kodeDosen = "D001";
        } else if ("mahasiswa".equals(role)) {
            username = "mhs672099001";
            nim = "672099001";
        }

        Session.login(userId, username, role, nim, kodeDosen);
        dispose();
        new MainFrame().setVisible(true);
    }
}
