package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.ProdiDAO;
import siakad.model.Prodi;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Validator;

/**
 * Logika layar Program Studi.
 */
public class ProdiViewModel extends BaseViewModel {

    private final ProdiDAO dao = new ProdiDAO();
    private List<Prodi> items = new ArrayList<>();

    public List<Prodi> getItems() {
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

    public boolean save(String namaProdi, String fakultasId) {
        try {
            Validator.requireNotBlank("Nama program studi", namaProdi);
            Validator.requireMaxLength("Nama program studi", namaProdi, 100);
            int idFakultas = bacaFakultasId(fakultasId);

            dao.insert(new Prodi(idFakultas, namaProdi.trim()));
            setMessage("Data berhasil disimpan.", false);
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

    public boolean update(String prodiId, String namaProdi, String fakultasId) {
        try {
            int id = Validator.parseInt("ID prodi", prodiId);
            Validator.requireNotBlank("Nama program studi", namaProdi);
            Validator.requireMaxLength("Nama program studi", namaProdi, 100);
            int idFakultas = bacaFakultasId(fakultasId);

            int baris = dao.update(new Prodi(id, idFakultas, namaProdi.trim(), null));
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

    public boolean delete(String prodiId) {
        try {
            int id = Validator.parseInt("ID prodi", prodiId);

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
            setMessage(DialogUtil.translateSql(e, "Prodi masih dipakai mahasiswa."), true);
            return false;
        }
    }

    /** Untuk mengisi combo fakultas di Panel. */
    public List<ComboItem> getFakultasOptions() {
        try {
            return dao.findFakultasOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    private int bacaFakultasId(String fakultasId) {
        if (fakultasId == null || fakultasId.trim().isEmpty()) {
            throw new IllegalArgumentException("Fakultas wajib dipilih.");
        }
        return Validator.parseInt("Fakultas", fakultasId);
    }
}
