package siakad.model;

public class KelasTersedia {
    private int kelasId;
    private String kodeMk;
    private String namaMk;
    private int sks;
    private String hurufKelas;
    private String namaDosen;
    private String kodeRuang;
    private String hari;
    private String jam;
    private int kapasitas;
    private int terisi;

    public KelasTersedia() {
    }

    public KelasTersedia(int kelasId, String kodeMk, String namaMk, int sks, String hurufKelas,
                         String namaDosen, String kodeRuang, String hari, String jam,
                         int kapasitas, int terisi) {
        this.kelasId = kelasId;
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.sks = sks;
        this.hurufKelas = hurufKelas;
        this.namaDosen = namaDosen;
        this.kodeRuang = kodeRuang;
        this.hari = hari;
        this.jam = jam;
        this.kapasitas = kapasitas;
        this.terisi = terisi;
    }

    public int getSisa() {
        return kapasitas - terisi;
    }

    public int getKelasId() {
        return kelasId;
    }

    public void setKelasId(int kelasId) {
        this.kelasId = kelasId;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public void setNamaMk(String namaMk) {
        this.namaMk = namaMk;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public String getHurufKelas() {
        return hurufKelas;
    }

    public void setHurufKelas(String hurufKelas) {
        this.hurufKelas = hurufKelas;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void setNamaDosen(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    public String getKodeRuang() {
        return kodeRuang;
    }

    public void setKodeRuang(String kodeRuang) {
        this.kodeRuang = kodeRuang;
    }

    public String getHari() {
        return hari;
    }

    public void setHari(String hari) {
        this.hari = hari;
    }

    public String getJam() {
        return jam;
    }

    public void setJam(String jam) {
        this.jam = jam;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public int getTerisi() {
        return terisi;
    }

    public void setTerisi(int terisi) {
        this.terisi = terisi;
    }
}