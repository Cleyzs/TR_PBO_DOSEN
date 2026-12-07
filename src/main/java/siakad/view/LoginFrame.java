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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import siakad.viewmodel.LoginViewModel;

/**
 * Jendela login.
 *
 * Komponen hanya membaca teks lalu memanggil LoginViewModel. Pemeriksaan
 * username, password, dan hash semuanya ada di ViewModel dan PasswordUtil.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField pwdPassword = new JPasswordField(18);
    private final JButton btnLogin = new JButton("Login");
    private final JLabel lblPesan = new JLabel(" ");
    private final LoginViewModel vm = new LoginViewModel();

    public LoginFrame() {
        setTitle("SIAKAD - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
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
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(14, 4, 4, 4);
        panelForm.add(btnLogin, gbc);

        lblPesan.setHorizontalAlignment(SwingConstants.CENTER);
        lblPesan.setForeground(Color.RED);
        lblPesan.setPreferredSize(new Dimension(320, 22));

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));
        panelBawah.add(lblPesan, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(panelForm, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        vm.addPropertyChangeListener(evt -> {
            if ("message".equals(evt.getPropertyName())) {
                lblPesan.setText(vm.getMessage());
                lblPesan.setForeground(vm.isError() ? Color.RED : new Color(0x2E7D32));
            }
        });

        btnLogin.addActionListener(e -> cobaLogin());
        pwdPassword.addActionListener(e -> cobaLogin());
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setLocationRelativeTo(null);
    }

    /** Mengirim isi field ke ViewModel; kalau berhasil, pindah ke MainFrame. */
    private void cobaLogin() {
        String username = txtUsername.getText();
        String password = new String(pwdPassword.getPassword());

        if (vm.login(username, password)) {
            dispose();
            new MainFrame().setVisible(true);
        } else {
            pwdPassword.setText("");
            pwdPassword.requestFocusInWindow();
        }
    }
}
