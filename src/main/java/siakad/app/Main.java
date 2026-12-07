package siakad.app;

import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import siakad.db.DatabaseConnection;
import siakad.view.LoginFrame;

/**
 * Titik masuk aplikasi SIAKAD.
 *
 * Sebelum menampilkan jendela login, aplikasi mencoba koneksi ke database.
 * Kalau gagal, pengguna diberi tahu dan aplikasi berhenti, supaya tidak
 * muncul error aneh jauh di dalam modul lain.
 */
public class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // koneksi berhasil, tidak ada yang perlu dilakukan di sini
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
