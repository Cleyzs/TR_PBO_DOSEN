package siakad.model;

public class KstRow {
    private int krsId;
    private String tahunAjaran;
    private int semester;
    private String kodeMk;
    private String namaMk;
    private int sks;
    private String hurufKelas;
    private String namaDosen;
    private String hari;
    private String jam;
    private String statusAmbil;
    private String nilaiHuruf;

    public KstRow() {
    }

    public KstRow(int krsId, String tahunAjaran, int semester, String kodeMk, String namaMk,
                  int sks, String hurufKelas, String namaDosen, String hari, String jam,
                  String statusAmbil, String nilaiHuruf) {
        this.krsId = krsId;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.sks = sks;
        this.hurufKelas = hurufKelas;
        this.namaDosen = namaDosen;
        this.hari = hari;
        this.jam = jam;
        this.statusAmbil = statusAmbil;
        this.nilaiHuruf = nilaiHuruf;
    }

    public int getKrsId() {
        return krsId;
    }

    public void setKrsId(int krsId) {
        this.krsId = krsId;
    }

    public String getTahunAjaran() {
        return tahunAjaran;
    }

    public void setTahunAjaran(String tahunAjaran) {
        this.tahunAjaran = tahunAjaran;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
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

    public String getStatusAmbil() {
        return statusAmbil;
    }

    public void setStatusAmbil(String statusAmbil) {
        this.statusAmbil = statusAmbil;
    }

    public String getNilaiHuruf() {
        return (nilaiHuruf == null || nilaiHuruf.isBlank()) ? "-" : nilaiHuruf;
    }

    public void setNilaiHuruf(String nilaiHuruf) {
        this.nilaiHuruf = nilaiHuruf;
    }
}