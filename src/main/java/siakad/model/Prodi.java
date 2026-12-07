package siakad.model;

/**
 * Satu baris tabel prodi.
 *
 * namaFakultas hanya dipakai untuk tampilan (hasil JOIN), tidak disimpan
 * ke tabel prodi.
 */
public class Prodi {

    private int prodiId;
    private int fakultasId;
    private String namaProdi;
    private String namaFakultas;

    /** Untuk data hasil JOIN yang sudah lengkap. */
    public Prodi(int prodiId, int fakultasId, String namaProdi, String namaFakultas) {
        this.prodiId = prodiId;
        this.fakultasId = fakultasId;
        this.namaProdi = namaProdi;
        this.namaFakultas = namaFakultas;
    }

    /** Untuk prodi baru yang akan di-insert. */
    public Prodi(int fakultasId, String namaProdi) {
        this.fakultasId = fakultasId;
        this.namaProdi = namaProdi;
    }

    public int getProdiId() {
        return prodiId;
    }

    public void setProdiId(int prodiId) {
        this.prodiId = prodiId;
    }

    public int getFakultasId() {
        return fakultasId;
    }

    public void setFakultasId(int fakultasId) {
        this.fakultasId = fakultasId;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public void setNamaProdi(String namaProdi) {
        this.namaProdi = namaProdi;
    }

    public String getNamaFakultas() {
        return namaFakultas;
    }

    public void setNamaFakultas(String namaFakultas) {
        this.namaFakultas = namaFakultas;
    }
}
