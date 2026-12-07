package siakad.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Pembungkus dialog Swing supaya teks dan judul pesan konsisten.
 *
 * Hanya View (Panel/Frame) yang boleh memanggil class ini.
 */
public class DialogUtil {

    private DialogUtil() {
    }

    /** Menampilkan pesan informasi. */
    public static void showInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Menampilkan pesan kesalahan. */
    public static void showError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Menanyakan konfirmasi Ya/Tidak.
     *
     * @return true kalau pengguna memilih Ya
     */
    public static boolean confirm(Component parent, String msg) {
        int pilihan = JOptionPane.showConfirmDialog(parent, msg, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return pilihan == JOptionPane.YES_OPTION;
    }

    /**
     * Menerjemahkan SQLException menjadi kalimat yang bisa dibaca pengguna.
     *
     * SQLState 23000 berarti pelanggaran integritas: foreign key masih
     * dipakai atau ada data duplikat.
     *
     * @param e      exception dari JDBC
     * @param fkHint penjelasan tambahan khusus modul, boleh string kosong
     */
    public static String translateSql(SQLException e, String fkHint) {
        if ("23000".equals(e.getSQLState())) {
            return "Operasi ditolak database (data masih dipakai atau duplikat). " + fkHint;
        }
        return "Operasi database gagal: " + e.getMessage();
    }
}
