package siakad.viewmodel;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.MahasiswaDAO;
import siakad.model.Mahasiswa;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Validator;

public class MahasiswaViewModel extends BaseViewModel {

    private final MahasiswaDAO dao = new MahasiswaDAO();
    private List<Mahasiswa> items = new ArrayList<>();

    public List<Mahasiswa> getItems() { return items; }

    public void load() {
        try {
            items = dao.findAll();
            firePropertyChange("items", null, items);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public List<ComboItem> getProdiOptions() {
        try {
            return dao.findProdiOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    public List<ComboItem> getDosenWaliOptions() {
        try {
            return dao.findDosenWaliOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    private static String clean(String s) { return s == null ? "" : s.trim(); }

    private Mahasiswa build(String nim, String nama, String tempatLahir, String tglLahir, String nik,
                            String noKk, String noHp, String email, String noRekening, String bank,
                            String prodiId, String kodeDosenWali) {
        nim = clean(nim);
        if (!nim.matches("\\d{9,10}")) throw new IllegalArgumentException("NIM harus 9 sampai 10 digit angka.");
        nama = clean(nama);
        if (nama.isEmpty()) throw new IllegalArgumentException("Nama mahasiswa wajib diisi.");
        if (nama.length() > 100) throw new IllegalArgumentException("Nama mahasiswa maksimal 100 karakter.");

        LocalDate tgl = null;
        if (!clean(tglLahir).isEmpty()) tgl = Validator.parseDate("Tanggal lahir", clean(tglLahir));

        nik = clean(nik);
        if (!nik.isEmpty() && !nik.matches("\\d{16}")) throw new IllegalArgumentException("NIK harus 16 digit angka.");
        noKk = clean(noKk);
        if (!noKk.isEmpty() && !noKk.matches("\\d{16}")) throw new IllegalArgumentException("No KK harus 16 digit angka.");
        noHp = clean(noHp);
        if (!noHp.isEmpty() && !noHp.matches("\\d+")) throw new IllegalArgumentException("No HP hanya boleh berisi angka.");
        email = clean(email);
        if (!email.isEmpty() && !Validator.isEmail(email)) throw new IllegalArgumentException("Format email tidak valid.");

        if (clean(prodiId).isEmpty()) throw new IllegalArgumentException("Program studi wajib dipilih.");
        int prodi;
        try {
            prodi = Integer.parseInt(clean(prodiId));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Program studi wajib dipilih.");
        }

        Mahasiswa m = new Mahasiswa();
        m.setNim(nim);
        m.setNama(nama);
        m.setTempatLahir(clean(tempatLahir));
        m.setTglLahir(tgl);
        m.setNik(nik);
        m.setNoKk(noKk);
        m.setNoHp(noHp);
        m.setEmail(email);
        m.setNoRekening(clean(noRekening));
        m.setBank(clean(bank));
        m.setProdiId(prodi);
        m.setKodeDosenWali(clean(kodeDosenWali));
        return m;
    }

    public boolean save(String nim, String nama, String tempatLahir, String tglLahir, String nik, String noKk,
                        String noHp, String email, String noRekening, String bank, String prodiId,
                        String kodeDosenWali) {
        try {
            dao.insert(build(nim, nama, tempatLahir, tglLahir, nik, noKk, noHp, email, noRekening, bank,
                    prodiId, kodeDosenWali));
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "NIM atau NIK sudah terdaftar."), true);
        }
        return false;
    }

    public boolean update(String nim, String nama, String tempatLahir, String tglLahir, String nik, String noKk,
                          String noHp, String email, String noRekening, String bank, String prodiId,
                          String kodeDosenWali) {
        try {
            int n = dao.update(build(nim, nama, tempatLahir, tglLahir, nik, noKk, noHp, email, noRekening,
                    bank, prodiId, kodeDosenWali));
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "NIM atau NIK sudah terdaftar."), true);
        }
        return false;
    }

    public boolean delete(String nim) {
        try {
            int n = dao.delete(clean(nim));
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Mahasiswa masih punya KST, tagihan, akun, atau data lain."), true);
        }
        return false;
    }
}
