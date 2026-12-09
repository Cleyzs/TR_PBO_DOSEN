package siakad.model;

public class Krs {
    private int krsId;
    private String nim;
    private int kelasId;
    private String statusAmbil;
    private String nilaiHuruf;

    public Krs() {
    }

    public Krs(int krsId, String nim, int kelasId, String statusAmbil, String nilaiHuruf) {
        this.krsId = krsId;
        this.nim = nim;
        this.kelasId = kelasId;
        this.statusAmbil = statusAmbil;
        this.nilaiHuruf = nilaiHuruf;
    }

    public int getKrsId() {
        return krsId;
    }

    public void setKrsId(int krsId) {
        this.krsId = krsId;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public int getKelasId() {
        return kelasId;
    }

    public void setKelasId(int kelasId) {
        this.kelasId = kelasId;
    }

    public String getStatusAmbil() {
        return statusAmbil;
    }

    public void setStatusAmbil(String statusAmbil) {
        this.statusAmbil = statusAmbil;
    }

    public String getNilaiHuruf() {
        return nilaiHuruf;
    }

    public void setNilaiHuruf(String nilaiHuruf) {
        this.nilaiHuruf = nilaiHuruf;
    }
}