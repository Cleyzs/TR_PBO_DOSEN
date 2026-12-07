package siakad.viewmodel;

import java.sql.SQLException;
import siakad.dao.UserDAO;
import siakad.model.User;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.PasswordUtil;
import siakad.util.Session;
import siakad.util.Validator;

/**
 * Logika halaman login.
 *
 * Alur: validasi input -> cari akun -> cocokkan password -> isi Session.
 */
public class LoginViewModel extends BaseViewModel {

    private final UserDAO userDao = new UserDAO();

    /**
     * Memeriksa username dan password, lalu mengisi Session kalau berhasil.
     *
     * @return true kalau login berhasil
     */
    public boolean login(String username, String password) {
        try {
            Validator.requireNotBlank("Username", username);
            Validator.requireNotBlank("Password", password);
        } catch (IllegalArgumentException e) {
            setMessage("Username dan password wajib diisi.", true);
            return false;
        }

        try {
            User u = userDao.findByUsername(username.trim());

            // Pesan sengaja sama untuk username tidak ada dan password salah,
            // supaya tidak membocorkan username mana yang terdaftar.
            if (u == null || !PasswordUtil.verify(password, u.getPasswordHash())) {
                setMessage("Username atau password salah.", true);
                return false;
            }

            Session.login(u.getUserId(), u.getUsername(), u.getRole(), u.getNim(), u.getKodeDosen());
            setMessage("Login berhasil.", false);
            return true;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }
}
