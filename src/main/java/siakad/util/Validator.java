package siakad.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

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

    public static void requireNotBlank(String fieldName, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
    }

    public static void requireMaxLength(String fieldName, String value, int max) {
        if (value != null && value.trim().length() > max) {
            throw new IllegalArgumentException(fieldName + " maksimal " + max + " karakter.");
        }
    }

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

    public static int parsePositiveInt(String fieldName, String value) {
        int angka = parseInt(fieldName, value);
        if (angka <= 0) {
            throw new IllegalArgumentException(fieldName + " harus lebih dari 0.");
        }
        return angka;
    }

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

    public static boolean isEmail(String value) {
        if (value == null) {
            return false;
        }
        return POLA_EMAIL.matcher(value.trim()).matches();
    }
}
