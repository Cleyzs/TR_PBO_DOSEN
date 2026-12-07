package siakad.model;

/**
 * Satu baris tabel users: akun untuk login.
 *
 * Password tidak disimpan di sini sebagai teks biasa, melainkan
 * passwordHash hasil PasswordUtil.hash.
 */
public class User {

    private int userId;
    private String username;
    private String passwordHash;
    private String role;
    private String nim;
    private String kodeDosen;

    /** Untuk data yang dibaca dari database (sudah punya user_id). */
    public User(int userId, String username, String passwordHash, String role,
                String nim, String kodeDosen) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.nim = nim;
        this.kodeDosen = kodeDosen;
    }

    /** Untuk akun baru yang akan di-insert (user_id diisi database). */
    public User(String username, String passwordHash, String role, String nim, String kodeDosen) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.nim = nim;
        this.kodeDosen = kodeDosen;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /** @return nim kalau role mahasiswa, selain itu null */
    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    /** @return kode dosen kalau role dosen, selain itu null */
    public String getKodeDosen() {
        return kodeDosen;
    }

    public void setKodeDosen(String kodeDosen) {
        this.kodeDosen = kodeDosen;
    }
}
