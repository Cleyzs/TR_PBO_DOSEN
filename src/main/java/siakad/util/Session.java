package siakad.util;

/**
 * Menyimpan pengguna yang sedang login.
 *
 * Sengaja memakai tipe dasar (int, String) supaya anggota B dan C tidak
 * perlu bergantung pada class siakad.model.User.
 */
public class Session {

    private static int userId;
    private static String username;
    private static String role;
    private static String nim;
    private static String kodeDosen;

    private Session() {
    }

    /**
     * Menyimpan data pengguna yang berhasil login.
     *
     * @param userId    primary key tabel users
     * @param username  username yang dipakai login
     * @param role      "admin", "dosen", atau "mahasiswa"
     * @param nim       diisi hanya untuk mahasiswa, selain itu null
     * @param kodeDosen diisi hanya untuk dosen, selain itu null
     */
    public static void login(int userId, String username, String role, String nim, String kodeDosen) {
        Session.userId = userId;
        Session.username = username;
        Session.role = role;
        Session.nim = nim;
        Session.kodeDosen = kodeDosen;
    }

    /** Mengosongkan seluruh data pengguna yang login. */
    public static void logout() {
        userId = 0;
        username = null;
        role = null;
        nim = null;
        kodeDosen = null;
    }

    public static boolean isLoggedIn() {
        return username != null;
    }

    public static int getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }

    /** @return nim pengguna, atau null kalau bukan mahasiswa */
    public static String getNim() {
        return nim;
    }

    /** @return kode dosen pengguna, atau null kalau bukan dosen */
    public static String getKodeDosen() {
        return kodeDosen;
    }

    public static boolean isAdmin() {
        return "admin".equals(role);
    }

    public static boolean isDosen() {
        return "dosen".equals(role);
    }

    public static boolean isMahasiswa() {
        return "mahasiswa".equals(role);
    }
}
