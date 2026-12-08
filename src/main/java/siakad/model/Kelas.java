package siakad.model;

import java.time.LocalTime;

public class Kelas {
    private int kelasId;
    private String kodeMk;
    private String hurufKelas;
    private int periodeId;
    private String kodeDosen;
    private String kodeRuang;
    private String hari;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private int kapasitas;
    private int jmlPertemuan = 16;
    // hanya tampilan (JOIN)
    private String namaMk;
    private String namaDosen;
    private String tahunAjaran;
    private int semester;

    public Kelas() {}

    public int getKelasId() { return kelasId; }
    public void setKelasId(int kelasId) { this.kelasId = kelasId; }
    public String getKodeMk() { return kodeMk; }
    public void setKodeMk(String kodeMk) { this.kodeMk = kodeMk; }
    public String getHurufKelas() { return hurufKelas; }
    public void setHurufKelas(String hurufKelas) { this.hurufKelas = hurufKelas; }
    public int getPeriodeId() { return periodeId; }
    public void setPeriodeId(int periodeId) { this.periodeId = periodeId; }
    public String getKodeDosen() { return kodeDosen; }
    public void setKodeDosen(String kodeDosen) { this.kodeDosen = kodeDosen; }
    public String getKodeRuang() { return kodeRuang; }
    public void setKodeRuang(String kodeRuang) { this.kodeRuang = kodeRuang; }
    public String getHari() { return hari; }
    public void setHari(String hari) { this.hari = hari; }
    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public void setJamSelesai(LocalTime jamSelesai) { this.jamSelesai = jamSelesai; }
    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }
    public int getJmlPertemuan() { return jmlPertemuan; }
    public void setJmlPertemuan(int jmlPertemuan) { this.jmlPertemuan = jmlPertemuan; }
    public String getNamaMk() { return namaMk; }
    public void setNamaMk(String namaMk) { this.namaMk = namaMk; }
    public String getNamaDosen() { return namaDosen; }
    public void setNamaDosen(String namaDosen) { this.namaDosen = namaDosen; }
    public String getTahunAjaran() { return tahunAjaran; }
    public void setTahunAjaran(String tahunAjaran) { this.tahunAjaran = tahunAjaran; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
}
