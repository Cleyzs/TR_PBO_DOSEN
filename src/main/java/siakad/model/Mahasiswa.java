package siakad.model;

import java.time.LocalDate;

public class Mahasiswa {
    private String nim;
    private String nama;
    private String tempatLahir;
    private LocalDate tglLahir;
    private String nik;
    private String noKk;
    private String noHp;
    private String email;
    private String noRekening;
    private String bank;
    private int prodiId;
    private String kodeDosenWali;
    // hanya tampilan (JOIN)
    private String namaProdi;
    private String namaDosenWali;

    public Mahasiswa() {}

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getTempatLahir() { return tempatLahir; }
    public void setTempatLahir(String tempatLahir) { this.tempatLahir = tempatLahir; }
    public LocalDate getTglLahir() { return tglLahir; }
    public void setTglLahir(LocalDate tglLahir) { this.tglLahir = tglLahir; }
    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }
    public String getNoKk() { return noKk; }
    public void setNoKk(String noKk) { this.noKk = noKk; }
    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNoRekening() { return noRekening; }
    public void setNoRekening(String noRekening) { this.noRekening = noRekening; }
    public String getBank() { return bank; }
    public void setBank(String bank) { this.bank = bank; }
    public int getProdiId() { return prodiId; }
    public void setProdiId(int prodiId) { this.prodiId = prodiId; }
    public String getKodeDosenWali() { return kodeDosenWali; }
    public void setKodeDosenWali(String kodeDosenWali) { this.kodeDosenWali = kodeDosenWali; }
    public String getNamaProdi() { return namaProdi; }
    public void setNamaProdi(String namaProdi) { this.namaProdi = namaProdi; }
    public String getNamaDosenWali() { return namaDosenWali; }
    public void setNamaDosenWali(String namaDosenWali) { this.namaDosenWali = namaDosenWali; }
}
