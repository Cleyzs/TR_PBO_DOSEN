package siakad.util;

import java.util.Objects;

/**
 * Isi untuk JComboBox yang membawa id di belakang label yang ditampilkan.
 *
 * Contoh: id = "D001", label = "D001 - Dosen Satu". Yang dilihat pengguna
 * hanya label, tetapi aplikasi memakai getId() untuk dikirim ke database.
 */
public class ComboItem {

    private final String id;
    private final String label;

    public ComboItem(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    /** JComboBox menampilkan hasil toString(), jadi cukup kembalikan label. */
    @Override
    public String toString() {
        return label;
    }

    /** Dua item dianggap sama kalau id-nya sama. */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ComboItem)) {
            return false;
        }
        ComboItem other = (ComboItem) obj;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
