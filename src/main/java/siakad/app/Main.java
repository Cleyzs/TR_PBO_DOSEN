package siakad.app;

import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import siakad.db.DatabaseConnection;
import siakad.util.UiTheme;
import siakad.view.LoginFrame;

public class Main {

    private Main() {
    }

    public static void main(String[] args) {
        UiTheme.installDefaults();

        try (Connection conn = DatabaseConnection.getConnection()) {

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Koneksi database gagal.\n"
                    + "Pastikan MySQL/MariaDB menyala dan database siasat_db sudah diimpor.\n\n"
                    + e.getMessage(),
                    "Koneksi database gagal",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
