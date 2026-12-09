package siakad.model;

import java.time.LocalDateTime;

public class Tugas {
    private int tugasId;
    private int kelasId;
    private String judul;
    private String deskripsi;
    private LocalDateTime tglDibuat;
    private LocalDateTime batasKumpul;
    private String kodeMk;
    private String namaMk;
    private String hurufKelas;

    public Tugas() {
    }

    public Tugas(int tugasId, int kelasId, String judul, String deskripsi,
                 LocalDateTime tglDibuat, LocalDateTime batasKumpul) {
        this.tugasId = tugasId;
        this.kelasId = kelasId;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.tglDibuat = tglDibuat;
        this.batasKumpul = batasKumpul;
    }

    public int getTugasId() {
        return tugasId;
    }

    public void setTugasId(int tugasId) {
        this.tugasId = tugasId;
    }

    public int getKelasId() {
        return kelasId;
    }

    public void setKelasId(int kelasId) {
        this.kelasId = kelasId;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public LocalDateTime getTglDibuat() {
        return tglDibuat;
    }

    public void setTglDibuat(LocalDateTime tglDibuat) {
        this.tglDibuat = tglDibuat;
    }

    public LocalDateTime getBatasKumpul() {
        return batasKumpul;
    }

    public void setBatasKumpul(LocalDateTime batasKumpul) {
        this.batasKumpul = batasKumpul;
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

    public String getHurufKelas() {
        return hurufKelas;
    }

    public void setHurufKelas(String hurufKelas) {
        this.hurufKelas = hurufKelas;
    }
}