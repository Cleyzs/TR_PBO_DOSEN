package siakad.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DialogUtil {

    private DialogUtil() {
    }

    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        int pilihan = JOptionPane.showConfirmDialog(parent, msg, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return pilihan == JOptionPane.YES_OPTION;
    }

    public static String translateSql(SQLException e, String fkHint) {
        if ("23000".equals(e.getSQLState())) {
            return "Operasi ditolak database (data masih dipakai atau duplikat). " + fkHint;
        }
        return "Operasi database gagal: " + e.getMessage();
    }
}
