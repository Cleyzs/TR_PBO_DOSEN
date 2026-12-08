package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.MataKuliahDAO;
import siakad.model.MataKuliah;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;

public class MataKuliahViewModel extends BaseViewModel {

    private final MataKuliahDAO dao = new MataKuliahDAO();
    private List<MataKuliah> items = new ArrayList<>();

    public List<MataKuliah> getItems() { return items; }

    public void load() {
        try {
            items = dao.findAll();
            firePropertyChange("items", null, items);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    private MataKuliah build(String kodeMk, String namaMk, String sks) {
        String kode = kodeMk == null ? "" : kodeMk.trim().toUpperCase();
        if (kode.isEmpty() || kode.length() > 10) {
            throw new IllegalArgumentException("Kode mata kuliah wajib diisi (maksimal 10 karakter).");
        }
        String nama = namaMk == null ? "" : namaMk.trim();
        if (nama.isEmpty()) throw new IllegalArgumentException("Nama mata kuliah wajib diisi.");
        if (nama.length() > 100) throw new IllegalArgumentException("Nama mata kuliah maksimal 100 karakter.");
        int nilaiSks;
        try {
            nilaiSks = Integer.parseInt(sks == null ? "" : sks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("SKS harus berupa angka 1 sampai 6.");
        }
        if (nilaiSks < 1 || nilaiSks > 6) throw new IllegalArgumentException("SKS harus berupa angka 1 sampai 6.");
        return new MataKuliah(kode, nama, nilaiSks);
    }

    public boolean save(String kodeMk, String namaMk, String sks) {
        try {
            dao.insert(build(kodeMk, namaMk, sks));
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Kode mata kuliah sudah terdaftar."), true);
        }
        return false;
    }

    public boolean update(String kodeMk, String namaMk, String sks) {
        try {
            int n = dao.update(build(kodeMk, namaMk, sks));
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
        return false;
    }

    public boolean delete(String kodeMk) {
        try {
            int n = dao.delete(kodeMk == null ? "" : kodeMk.trim().toUpperCase());
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Mata kuliah masih dipakai kelas atau menjadi prasyarat."), true);
        }
        return false;
    }
}
