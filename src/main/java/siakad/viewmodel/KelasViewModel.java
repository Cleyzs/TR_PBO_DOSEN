package siakad.viewmodel;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import siakad.dao.KelasDAO;
import siakad.model.Kelas;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Validator;

public class KelasViewModel extends BaseViewModel {

    private static final List<String> HARI = Arrays.asList("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu");

    private final KelasDAO dao = new KelasDAO();
    private List<Kelas> items = new ArrayList<>();

    public List<Kelas> getItems() { return items; }

    public void load() {
        try {
            items = dao.findAll();
            firePropertyChange("items", null, items);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    /** periodeId kosong = semua periode. */
    public void loadByPeriode(String periodeId) {
        if (periodeId == null || periodeId.trim().isEmpty()) { load(); return; }
        try {
            items = dao.findByPeriode(Integer.parseInt(periodeId.trim()));
            firePropertyChange("items", null, items);
        } catch (NumberFormatException e) {
            load();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    private static String clean(String s) { return s == null ? "" : s.trim(); }

    private List<ComboItem> safe(java.util.concurrent.Callable<List<ComboItem>> c) {
        try {
            return c.call();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        } catch (Exception e) {
            setMessage("Operasi database gagal: " + e.getMessage(), true);
        }
        return new ArrayList<>();
    }

    public List<ComboItem> getMkOptions() { return safe(dao::findMkOptions); }
    public List<ComboItem> getDosenOptions() { return safe(dao::findDosenOptions); }
    public List<ComboItem> getPeriodeOptions() { return safe(dao::findPeriodeOptions); }
    public List<ComboItem> getRuangOptions() { return safe(dao::findRuangOptions); }

    private Kelas build(int kelasId, String kodeMk, String hurufKelas, String periodeId, String kodeDosen,
                        String kodeRuang, String hari, String jamMulai, String jamSelesai, String kapasitas,
                        String jmlPertemuan) {
        if (clean(kodeMk).isEmpty() || clean(periodeId).isEmpty() || clean(kodeDosen).isEmpty()) {
            throw new IllegalArgumentException("Mata kuliah, periode, dan dosen wajib dipilih.");
        }
        String huruf = clean(hurufKelas).toUpperCase();
        if (!huruf.matches("[A-Z]")) throw new IllegalArgumentException("Huruf kelas harus satu huruf (A-Z).");
        if (!HARI.contains(clean(hari))) throw new IllegalArgumentException("Hari tidak valid.");
        LocalTime mulai = Validator.parseTime("Jam", clean(jamMulai));
        LocalTime selesai = Validator.parseTime("Jam", clean(jamSelesai));
        if (!selesai.isAfter(mulai)) throw new IllegalArgumentException("Jam selesai harus setelah jam mulai.");
        int kap;
        try {
            kap = Integer.parseInt(clean(kapasitas));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        if (kap < 1) throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        int pertemuan = 16;
        if (!clean(jmlPertemuan).isEmpty()) pertemuan = Validator.parsePositiveInt("Jumlah pertemuan", clean(jmlPertemuan));

        Kelas k = new Kelas();
        k.setKelasId(kelasId);
        k.setKodeMk(clean(kodeMk));
        k.setHurufKelas(huruf);
        k.setPeriodeId(Validator.parseInt("Periode", clean(periodeId)));
        k.setKodeDosen(clean(kodeDosen));
        k.setKodeRuang(clean(kodeRuang).isEmpty() ? null : clean(kodeRuang));
        k.setHari(clean(hari));
        k.setJamMulai(mulai);
        k.setJamSelesai(selesai);
        k.setKapasitas(kap);
        k.setJmlPertemuan(pertemuan);
        return k;
    }

    private boolean bentrok(Kelas k) throws SQLException {
        return dao.isBentrok(k.getPeriodeId(), k.getHari(), k.getJamMulai().toString(),
                k.getJamSelesai().toString(), k.getKodeRuang(), k.getKodeDosen(), k.getKelasId());
    }

    public boolean save(String kodeMk, String hurufKelas, String periodeId, String kodeDosen, String kodeRuang,
                        String hari, String jamMulai, String jamSelesai, String kapasitas, String jmlPertemuan) {
        try {
            Kelas k = build(0, kodeMk, hurufKelas, periodeId, kodeDosen, kodeRuang, hari, jamMulai,
                    jamSelesai, kapasitas, jmlPertemuan);
            if (bentrok(k)) {
                setMessage("Jadwal bentrok dengan kelas lain pada ruang atau dosen yang sama.", true);
                return false;
            }
            dao.insert(k);
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Kelas dengan MK, huruf, dan periode yang sama sudah ada."), true);
        }
        return false;
    }

    public boolean update(String kelasId, String kodeMk, String hurufKelas, String periodeId, String kodeDosen,
                          String kodeRuang, String hari, String jamMulai, String jamSelesai, String kapasitas,
                          String jmlPertemuan) {
        try {
            if (clean(kelasId).isEmpty()) throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
            Kelas k = build(Validator.parseInt("ID kelas", clean(kelasId)), kodeMk, hurufKelas, periodeId,
                    kodeDosen, kodeRuang, hari, jamMulai, jamSelesai, kapasitas, jmlPertemuan);
            if (bentrok(k)) {
                setMessage("Jadwal bentrok dengan kelas lain pada ruang atau dosen yang sama.", true);
                return false;
            }
            int n = dao.update(k);
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Kelas dengan MK, huruf, dan periode yang sama sudah ada."), true);
        }
        return false;
    }

    public boolean delete(String kelasId) {
        try {
            if (clean(kelasId).isEmpty()) throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
            int n = dao.delete(Validator.parseInt("ID kelas", clean(kelasId)));
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Kelas sudah punya peserta KST atau tugas."), true);
        }
        return false;
    }
}
