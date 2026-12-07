package siakad.util;

public class Session {

    private static int userId;
    private static String username;
    private static String role;
    private static String nim;
    private static String kodeDosen;

    private Session() {
    }

    public static void login(int userId, String username, String role, String nim, String kodeDosen) {
        Session.userId = userId;
        Session.username = username;
        Session.role = role;
        Session.nim = nim;
        Session.kodeDosen = kodeDosen;
    }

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

    public static String getNim() {
        return nim;
    }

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
