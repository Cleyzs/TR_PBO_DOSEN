package siakad.model;

import java.time.LocalDateTime;

public class PengumpulanTugas {
    private int pengumpulanId;
    private int tugasId;
    private int krsId;
    private LocalDateTime tglKumpul;
    private String jawaban;
    private Double nilaiTugas;

    public PengumpulanTugas() {
    }

    public PengumpulanTugas(int pengumpulanId, int tugasId, int krsId,
                            LocalDateTime tglKumpul, String jawaban, Double nilaiTugas) {
        this.pengumpulanId = pengumpulanId;
        this.tugasId = tugasId;
        this.krsId = krsId;
        this.tglKumpul = tglKumpul;
        this.jawaban = jawaban;
        this.nilaiTugas = nilaiTugas;
    }

    public int getPengumpulanId() {
        return pengumpulanId;
    }

    public void setPengumpulanId(int pengumpulanId) {
        this.pengumpulanId = pengumpulanId;
    }

    public int getTugasId() {
        return tugasId;
    }

    public void setTugasId(int tugasId) {
        this.tugasId = tugasId;
    }

    public int getKrsId() {
        return krsId;
    }

    public void setKrsId(int krsId) {
        this.krsId = krsId;
    }

    public LocalDateTime getTglKumpul() {
        return tglKumpul;
    }

    public void setTglKumpul(LocalDateTime tglKumpul) {
        this.tglKumpul = tglKumpul;
    }

    public String getJawaban() {
        return jawaban;
    }

    public void setJawaban(String jawaban) {
        this.jawaban = jawaban;
    }

    public Double getNilaiTugas() {
        return nilaiTugas;
    }

    public void setNilaiTugas(Double nilaiTugas) {
        this.nilaiTugas = nilaiTugas;
    }
}