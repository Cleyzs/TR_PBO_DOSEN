package siakad.model;

import java.time.LocalDateTime;

/**
 * Satu baris tabel periode (tahun ajaran + semester).
 *
 * semester: 1 = ganjil, 2 = genap, 3 = pendek.
 * Hanya satu periode yang boleh aktif pada satu waktu.
 */
public class Periode {

    private int periodeId;
    private String tahunAjaran;
    private int semester;
    private LocalDateTime regMulai;
    private LocalDateTime regSelesai;
    private boolean aktif;

    public Periode(int periodeId, String tahunAjaran, int semester,
                   LocalDateTime regMulai, LocalDateTime regSelesai, boolean aktif) {
        this.periodeId = periodeId;
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
        this.regMulai = regMulai;
        this.regSelesai = regSelesai;
        this.aktif = aktif;
    }

    /** Untuk periode baru; status aktif selalu false (diatur lewat setAktif). */
    public Periode(String tahunAjaran, int semester,
                   LocalDateTime regMulai, LocalDateTime regSelesai) {
        this.tahunAjaran = tahunAjaran;
        this.semester = semester;
        this.regMulai = regMulai;
        this.regSelesai = regSelesai;
        this.aktif = false;
    }

    public int getPeriodeId() {
        return periodeId;
    }

    public void setPeriodeId(int periodeId) {
        this.periodeId = periodeId;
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

    public LocalDateTime getRegMulai() {
        return regMulai;
    }

    public void setRegMulai(LocalDateTime regMulai) {
        this.regMulai = regMulai;
    }

    public LocalDateTime getRegSelesai() {
        return regSelesai;
    }

    public void setRegSelesai(LocalDateTime regSelesai) {
        this.regSelesai = regSelesai;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
