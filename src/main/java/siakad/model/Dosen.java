package siakad.model;

public class Dosen {
    private String kodeDosen;
    private String nama;
    private String tipe;

    public Dosen() {}

    public Dosen(String kodeDosen, String nama, String tipe) {
        this.kodeDosen = kodeDosen;
        this.nama = nama;
        this.tipe = tipe;
    }

    public String getKodeDosen() { return kodeDosen; }
    public void setKodeDosen(String kodeDosen) { this.kodeDosen = kodeDosen; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }
}
