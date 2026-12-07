package siakad.viewmodel;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.PeriodeDAO;
import siakad.model.Periode;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.Validator;

/**
 * Logika layar Periode Kuliah, termasuk menjadikan satu periode aktif.
 */
public class PeriodeViewModel extends BaseViewModel {

    private final PeriodeDAO dao = new PeriodeDAO();
    private List<Periode> items = new ArrayList<>();

    public List<Periode> getItems() {
        return items;
    }

    public void load() {
        try {
            items = dao.findAll();
            firePropertyChange("items", null, items);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public boolean save(String tahunAjaran, String semester, String regMulai, String regSelesai) {
        try {
            LocalDateTime mulai = null;
            LocalDateTime selesai = null;
            validasi(tahunAjaran, semester, regMulai, regSelesai);
            mulai = bacaWaktu(regMulai);
            selesai = bacaWaktu(regSelesai);

            dao.insert(new Periode(tahunAjaran.trim(), Integer.parseInt(semester.trim()),
                    mulai, selesai));
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e,
                    "Periode dengan tahun ajaran dan semester sama sudah ada."), true);
            return false;
        }
    }

    public boolean update(String periodeId, String tahunAjaran, String semester,
                          String regMulai, String regSelesai) {
        try {
            int id = Validator.parseInt("ID periode", periodeId);
            validasi(tahunAjaran, semester, regMulai, regSelesai);
            LocalDateTime mulai = bacaWaktu(regMulai);
            LocalDateTime selesai = bacaWaktu(regSelesai);

            int baris = dao.update(new Periode(id, tahunAjaran.trim(),
                    Integer.parseInt(semester.trim()), mulai, selesai, false));
            if (baris == 0) {
                setMessage("Data tidak ditemukan.", true);
                return false;
            }
            setMessage("Data berhasil diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e,
                    "Periode dengan tahun ajaran dan semester sama sudah ada."), true);
            return false;
        }
    }

    public boolean delete(String periodeId) {
        try {
            int id = Validator.parseInt("ID periode", periodeId);

            int baris = dao.delete(id);
            if (baris == 0) {
                setMessage("Data tidak ditemukan.", true);
                return false;
            }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e,
                    "Periode masih dipakai kelas, KST, atau tagihan."), true);
            return false;
        }
    }

    /** Menjadikan satu periode aktif; periode lain otomatis tidak aktif. */
    public boolean jadikanAktif(String periodeId) {
        try {
            int id = Validator.parseInt("ID periode", periodeId);
            dao.setAktif(id);
            setMessage("Periode aktif diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            load();
            return false;
        }
    }

    private void validasi(String tahunAjaran, String semester, String regMulai, String regSelesai) {
        if (tahunAjaran == null || !tahunAjaran.trim().matches("\\d{4}-\\d{4}")) {
            throw new IllegalArgumentException("Tahun ajaran harus berformat 2026-2027.");
        }
        String[] tahun = tahunAjaran.trim().split("-");
        int awal = Integer.parseInt(tahun[0]);
        int akhir = Integer.parseInt(tahun[1]);
        if (akhir != awal + 1) {
            throw new IllegalArgumentException("Tahun ajaran harus berformat 2026-2027.");
        }

        int smt;
        try {
            smt = Integer.parseInt(semester == null ? "" : semester.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Semester harus 1, 2, atau 3.");
        }
        if (smt < 1 || smt > 3) {
            throw new IllegalArgumentException("Semester harus 1, 2, atau 3.");
        }

        LocalDateTime mulai = bacaWaktu(regMulai);
        LocalDateTime selesai = bacaWaktu(regSelesai);
        if (mulai != null && selesai != null && selesai.isBefore(mulai)) {
            throw new IllegalArgumentException("Akhir registrasi harus setelah awal registrasi.");
        }
    }

    /** String kosong berarti tanggal registrasi tidak diisi (null). */
    private LocalDateTime bacaWaktu(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            return Validator.parseDateTime("Masa registrasi", teks);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Masa registrasi harus berformat yyyy-MM-dd HH:mm.");
        }
    }
}
