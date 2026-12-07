package siakad.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    public static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final int ITERATIONS = 65536;
    public static final int KEY_LENGTH = 256;
    public static final int SALT_BYTES = 16;

    private static final String PREFIX = "pbkdf2";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] hasil = hitung(plain.toCharArray(), salt, ITERATIONS, KEY_LENGTH);

        return PREFIX
                + "$" + ITERATIONS
                + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(hasil);
    }

    public static boolean verify(String plain, String stored) {
        if (plain == null || stored == null) {
            return false;
        }

        String[] bagian = stored.split("\\$");
        if (bagian.length != 4 || !PREFIX.equals(bagian[0])) {
            return false;
        }

        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] target = Base64.getDecoder().decode(bagian[3]);
            if (iterasi <= 0 || salt.length == 0 || target.length == 0) {
                return false;
            }

            byte[] hasil = hitung(plain.toCharArray(), salt, iterasi, target.length * 8);
            return MessageDigest.isEqual(target, hasil);
        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    private static byte[] hitung(char[] plain, byte[] salt, int iterasi, int panjangBit) {
        PBEKeySpec spec = new PBEKeySpec(plain, salt, iterasi, panjangBit);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Gagal menghitung hash password: " + e.getMessage(), e);
        } finally {
            spec.clearPassword();
        }
    }
}
