package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.RuangDAO;
import siakad.model.Ruang;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.Validator;

/**
 * Logika layar Ruang.
 */
public class RuangViewModel extends BaseViewModel {

    private final RuangDAO dao = new RuangDAO();
    private List<Ruang> items = new ArrayList<>();

    public List<Ruang> getItems() {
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

    public boolean save(String kodeRuang, String kapasitas) {
        try {
            String kode = validasiKode(kodeRuang);
            int kap = validasiKapasitas(kapasitas);

            dao.insert(new Ruang(kode, kap));
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Kode ruang sudah dipakai."), true);
            return false;
        }
    }

    public boolean update(String kodeRuang, String kapasitas) {
        try {
            String kode = validasiKode(kodeRuang);
            int kap = validasiKapasitas(kapasitas);

            int baris = dao.update(new Ruang(kode, kap));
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
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public boolean delete(String kodeRuang) {
        try {
            Validator.requireNotBlank("Kode ruang", kodeRuang);

            int baris = dao.delete(kodeRuang.trim().toUpperCase());
            if (baris == 0) {
                setMessage("Data tidak ditemukan.", true);
                return false;
            }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage("Kode ruang wajib diisi (maksimal 10 karakter).", true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Ruang masih dipakai jadwal kuliah."), true);
            return false;
        }
    }

    private String validasiKode(String kodeRuang) {
        if (kodeRuang == null || kodeRuang.trim().isEmpty() || kodeRuang.trim().length() > 10) {
            throw new IllegalArgumentException("Kode ruang wajib diisi (maksimal 10 karakter).");
        }
        return kodeRuang.trim().toUpperCase();
    }

    private int validasiKapasitas(String kapasitas) {
        int kap;
        try {
            kap = Integer.parseInt(kapasitas == null ? "" : kapasitas.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        if (kap < 1) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        return kap;
    }
}
