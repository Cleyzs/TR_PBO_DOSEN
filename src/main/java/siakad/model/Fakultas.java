package siakad.model;

public class Fakultas {

    private int fakultasId;
    private String nama;

    public Fakultas(int fakultasId, String nama) {
        this.fakultasId = fakultasId;
        this.nama = nama;
    }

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
