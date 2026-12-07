package siakad.util;

/**
 * Hash dan verifikasi password memakai PBKDF2WithHmacSHA256.
 *
 * Format yang disimpan di kolom users.password_hash:
 * pbkdf2$65536$&lt;salt base64&gt;$&lt;hash base64&gt;
 *
 * CATATAN: pada langkah A1 class ini masih kerangka. Isinya dikerjakan
 * pada langkah A2.
 */
public class PasswordUtil {

    public static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final int ITERATIONS = 65536;
    public static final int KEY_LENGTH = 256;   // bit
    public static final int SALT_BYTES = 16;

    private PasswordUtil() {
    }

    /**
     * Membuat hash baru dari password teks biasa.
     *
     * @param plain password yang diketik pengguna
     * @return teks dengan format pbkdf2$iterasi$salt$hash
     */
    public static String hash(String plain) {
        throw new UnsupportedOperationException("PasswordUtil.hash dikerjakan pada langkah A2.");
    }

    /**
     * Memeriksa password teks biasa terhadap hash yang tersimpan.
     *
     * @param plain  password yang diketik pengguna
     * @param stored isi kolom users.password_hash
     * @return true kalau cocok, false kalau tidak cocok atau format salah
     */
    public static boolean verify(String plain, String stored) {
        throw new UnsupportedOperationException("PasswordUtil.verify dikerjakan pada langkah A2.");
    }
}
