package siakad.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Kumpulan pemeriksaan input.
 *
 * Semua method melempar IllegalArgumentException dengan pesan yang sudah
 * siap ditampilkan ke pengguna, jadi ViewModel cukup menangkap exception
 * dan memanggil setMessage(e.getMessage(), true).
 */
public class Validator {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FORMAT_TANGGAL_WAKTU =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH:mm");

    private static final Pattern POLA_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validator() {
    }

    /**
     * Memastikan nilai tidak null dan tidak hanya berisi spasi.
     *
     * @throws IllegalArgumentException kalau kosong
     */
    public static void requireNotBlank(String fieldName, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
    }

    /**
     * Memastikan panjang nilai (setelah di-trim) tidak melebihi batas.
     *
     * @throws IllegalArgumentException kalau terlalu panjang
     */
    public static void requireMaxLength(String fieldName, String value, int max) {
        if (value != null && value.trim().length() > max) {
            throw new IllegalArgumentException(fieldName + " maksimal " + max + " karakter.");
        }
    }

    /**
     * Mengubah teks menjadi int.
     *
     * @throws IllegalArgumentException kalau bukan angka
     */
    public static int parseInt(String fieldName, String value) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka.");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka.");
        }
    }

    /**
     * Mengubah teks menjadi int yang harus lebih besar dari nol.
     *
     * @throws IllegalArgumentException kalau bukan angka atau kurang dari 1
     */
    public static int parsePositiveInt(String fieldName, String value) {
        int angka = parseInt(fieldName, value);
        if (angka <= 0) {
            throw new IllegalArgumentException(fieldName + " harus lebih dari 0.");
        }
        return angka;
    }

    /**
     * Mengubah teks menjadi double.
     *
     * @throws IllegalArgumentException kalau bukan angka
     */
    public static double parseDouble(String fieldName, String value) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka.");
        }
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka.");
        }
    }

    /**
     * Mengubah teks menjadi tanggal.
     *
     * @throws IllegalArgumentException kalau formatnya bukan yyyy-MM-dd
     */
    public static LocalDate parseDate(String fieldName, String value) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " harus berformat yyyy-MM-dd.");
        }
        try {
            return LocalDate.parse(value.trim(), FORMAT_TANGGAL);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " harus berformat yyyy-MM-dd.");
        }
    }

    /**
     * Mengubah teks menjadi tanggal dan waktu.
     *
     * @throws IllegalArgumentException kalau formatnya bukan yyyy-MM-dd HH:mm
     */
    public static LocalDateTime parseDateTime(String fieldName, String value) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " harus berformat yyyy-MM-dd HH:mm.");
        }
        try {
            return LocalDateTime.parse(value.trim(), FORMAT_TANGGAL_WAKTU);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " harus berformat yyyy-MM-dd HH:mm.");
        }
    }

    /**
     * Mengubah teks menjadi jam.
     *
     * @throws IllegalArgumentException kalau formatnya bukan HH:mm
     */
    public static LocalTime parseTime(String fieldName, String value) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " harus berformat HH:mm.");
        }
        try {
            return LocalTime.parse(value.trim(), FORMAT_JAM);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(fieldName + " harus berformat HH:mm.");
        }
    }

    /**
     * Memeriksa apakah nilai hanya berisi angka dengan panjang tertentu.
     * Kalau length kurang dari atau sama dengan nol, panjangnya tidak diperiksa.
     */
    public static boolean isDigits(String value, int length) {
        if (value == null) {
            return false;
        }
        String teks = value.trim();
        if (length > 0 && teks.length() != length) {
            return false;
        }
        if (teks.isEmpty()) {
            return false;
        }
        for (int i = 0; i < teks.length(); i++) {
            if (!Character.isDigit(teks.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Pemeriksaan sederhana bentuk alamat email. */
    public static boolean isEmail(String value) {
        if (value == null) {
            return false;
        }
        return POLA_EMAIL.matcher(value.trim()).matches();
    }
}
