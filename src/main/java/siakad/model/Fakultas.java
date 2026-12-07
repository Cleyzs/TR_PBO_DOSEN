package siakad.model;

/**
 * Satu baris tabel fakultas.
 */
public class Fakultas {

    private int fakultasId;
    private String nama;

    /** Untuk data dari database. */
    public Fakultas(int fakultasId, String nama) {
        this.fakultasId = fakultasId;
        this.nama = nama;
    }

    /** Untuk fakultas baru yang akan di-insert. */
    public Fakultas(String nama) {
        this.nama = nama;
    }

    public int getFakultasId() {
        return fakultasId;
    }

    public void setFakultasId(int fakultasId) {
        this.fakultasId = fakultasId;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }
}
