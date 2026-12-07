package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.UserDAO;
import siakad.model.User;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.PasswordUtil;
import siakad.util.Session;
import siakad.util.Validator;

/**
 * Logika layar Pengelolaan Akun.
 *
 * Aturan penting: password selalu di-hash sebelum disimpan, dan akun yang
 * sedang dipakai tidak boleh dihapus.
 */
public class UserViewModel extends BaseViewModel {

    private final UserDAO dao = new UserDAO();
    private List<User> items = new ArrayList<>();

    public List<User> getItems() {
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

    public boolean save(String username, String password, String role, String nim, String kodeDosen) {
        try {
            validasiUsername(username);
            validasiPassword(password);
            String roleBersih = validasiRole(role);
            String nimBersih = nimUntukRole(roleBersih, nim);
            String dosenBersih = dosenUntukRole(roleBersih, kodeDosen);

            User u = new User(username.trim(), PasswordUtil.hash(password),
                    roleBersih, nimBersih, dosenBersih);
            dao.insert(u);
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Username atau data mahasiswa/dosen sudah dipakai."), true);
            return false;
        }
    }

    public boolean update(String userId, String username, String role, String nim, String kodeDosen) {
        try {
            int id = Validator.parseInt("ID akun", userId);
            validasiUsername(username);
            String roleBersih = validasiRole(role);
            String nimBersih = nimUntukRole(roleBersih, nim);
            String dosenBersih = dosenUntukRole(roleBersih, kodeDosen);

            User u = new User(id, username.trim(), null, roleBersih, nimBersih, dosenBersih);
            int baris = dao.update(u);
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
            setMessage(DialogUtil.translateSql(e, "Username atau data mahasiswa/dosen sudah dipakai."), true);
            return false;
        }
    }

    public boolean delete(String userId) {
        try {
            int id = Validator.parseInt("ID akun", userId);

            if (id == Session.getUserId()) {
                setMessage("Akun yang sedang dipakai tidak dapat dihapus.", true);
                return false;
            }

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
            setMessage(DialogUtil.translateSql(e, "Akun tidak dapat dihapus."), true);
            return false;
        }
    }

    /** Mengganti password akun dengan hash baru. */
    public boolean resetPassword(String userId, String passwordBaru) {
        try {
            int id = Validator.parseInt("ID akun", userId);
            validasiPassword(passwordBaru);

            int baris = dao.updatePassword(id, PasswordUtil.hash(passwordBaru));
            if (baris == 0) {
                setMessage("Data tidak ditemukan.", true);
                return false;
            }
            setMessage("Password berhasil direset.", false);
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public List<ComboItem> getMahasiswaOptions() {
        try {
            return dao.findMahasiswaOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    public List<ComboItem> getDosenOptions() {
        try {
            return dao.findDosenOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    private void validasiUsername(String username) {
        int panjang = username == null ? 0 : username.trim().length();
        if (panjang < 3 || panjang > 50) {
            throw new IllegalArgumentException("Username harus 3 sampai 50 karakter.");
        }
    }

    private void validasiPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }
    }

    private String validasiRole(String role) {
        if (!"admin".equals(role) && !"dosen".equals(role) && !"mahasiswa".equals(role)) {
            throw new IllegalArgumentException("Role tidak valid.");
        }
        return role;
    }

    /** Admin tidak boleh punya nim; mahasiswa wajib punya nim. */
    private String nimUntukRole(String role, String nim) {
        if ("mahasiswa".equals(role)) {
            if (nim == null || nim.trim().isEmpty()) {
                throw new IllegalArgumentException("NIM wajib dipilih untuk role mahasiswa.");
            }
            return nim.trim();
        }
        return null;
    }

    /** Admin dan mahasiswa tidak boleh punya kode dosen; dosen wajib punya. */
    private String dosenUntukRole(String role, String kodeDosen) {
        if ("dosen".equals(role)) {
            if (kodeDosen == null || kodeDosen.trim().isEmpty()) {
                throw new IllegalArgumentException("Dosen wajib dipilih untuk role dosen.");
            }
            return kodeDosen.trim();
        }
        return null;
    }
}
