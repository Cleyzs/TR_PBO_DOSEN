package siakad.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu-satunya pintu masuk ke database siasat_db.
 *
 * Semua DAO memakai class ini, jadi kalau URL/user/password berubah
 * (misalnya MySQL dipindah ke port lain), hanya file ini yang diubah.
 */
public class DatabaseConnection {

    public static final String URL = "jdbc:mariadb://localhost:3306/siasat_db";
    public static final String USER = "root";
    public static final String PASSWORD = "";

    private DatabaseConnection() {
        // class utilitas: tidak perlu dibuat objeknya
    }

    /**
     * Membuka koneksi baru ke siasat_db.
     *
     * @return koneksi yang masih terbuka, pemanggil yang wajib menutupnya
     *         (pakai try-with-resources)
     * @throws SQLException kalau driver tidak ada atau server menolak koneksi
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
