package siakad.model;

/**
 * Satu baris tabel ruang. Kode ruang adalah primary key (bukan auto increment),
 * jadi tidak berubah setelah data dibuat.
 */
public class Ruang {

    private String kodeRuang;
    private int kapasitas;

    public Ruang(String kodeRuang, int kapasitas) {
        this.kodeRuang = kodeRuang;
        this.kapasitas = kapasitas;
    }

    public String getKodeRuang() {
        return kodeRuang;
    }

    /** Kode ruang selalu disimpan dalam huruf besar. */
    public void setKodeRuang(String kodeRuang) {
        this.kodeRuang = kodeRuang == null ? null : kodeRuang.toUpperCase();
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }
}
