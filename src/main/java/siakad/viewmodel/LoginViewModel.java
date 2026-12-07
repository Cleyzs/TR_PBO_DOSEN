package siakad.viewmodel;

import java.sql.SQLException;
import siakad.dao.UserDAO;
import siakad.model.User;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.PasswordUtil;
import siakad.util.Session;
import siakad.util.Validator;

public class LoginViewModel extends BaseViewModel {

    private final UserDAO userDao = new UserDAO();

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
