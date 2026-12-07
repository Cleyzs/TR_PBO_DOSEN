package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.User;
import siakad.util.ComboItem;

/**
 * Akses tabel users, ditambah dua query untuk mengisi combo box
 * NIM mahasiswa dan kode dosen.
 *
 * Semua method memakai PreparedStatement dan try-with-resources.
 */
public class UserDAO {

    /** Mencari akun berdasarkan username; null kalau tidak ada. */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, role, nim, kode_dosen "
                + "FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return baca(rs);
                }
            }
        }
        return null;
    }

    /** Semua akun, urut user_id. */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT user_id, username, password_hash, role, nim, kode_dosen "
                + "FROM users ORDER BY user_id";
        List<User> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(baca(rs));
            }
        }
        return hasil;
    }

    /**
     * Menambah akun. passwordHash harus sudah berupa hasil PasswordUtil.hash.
     *
     * @return jumlah baris yang ditambahkan
     */
    public int insert(User u) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, nim, kode_dosen) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRole());
            isiAtauNull(ps, 4, u.getNim());
            isiAtauNull(ps, 5, u.getKodeDosen());
            return ps.executeUpdate();
        }
    }

    /**
     * Mengubah username, role, nim, dan kode dosen. Password tidak diubah
     * di sini; gunakan updatePassword.
     *
     * @return jumlah baris yang berubah
     */
    public int update(User u) throws SQLException {
        String sql = "UPDATE users SET username = ?, role = ?, nim = ?, kode_dosen = ? "
                + "WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getRole());
            isiAtauNull(ps, 3, u.getNim());
            isiAtauNull(ps, 4, u.getKodeDosen());
            ps.setInt(5, u.getUserId());
            return ps.executeUpdate();
        }
    }

    /** Mengganti password dengan hash baru. */
    public int updatePassword(int userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            return ps.executeUpdate();
        }
    }

    /** Menghapus akun. */
    public int delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate();
        }
    }

    /** Isi combo NIM mahasiswa: id = nim, label = "nim - nama". */
    public List<ComboItem> findMahasiswaOptions() throws SQLException {
        String sql = "SELECT nim, nama FROM mahasiswa ORDER BY nim";
        List<ComboItem> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String nim = rs.getString("nim");
                hasil.add(new ComboItem(nim, nim + " - " + rs.getString("nama")));
            }
        }
        return hasil;
    }

    /** Isi combo dosen: id = kode_dosen, label = "kode - nama". */
    public List<ComboItem> findDosenOptions() throws SQLException {
        String sql = "SELECT kode_dosen, nama FROM dosen ORDER BY kode_dosen";
        List<ComboItem> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kode = rs.getString("kode_dosen");
                hasil.add(new ComboItem(kode, kode + " - " + rs.getString("nama")));
            }
        }
        return hasil;
    }

    private User baca(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("role"),
                rs.getString("nim"),
                rs.getString("kode_dosen"));
    }

    /** Kolom nim / kode_dosen nullable; string kosong disimpan sebagai NULL. */
    private void isiAtauNull(PreparedStatement ps, int index, String nilai) throws SQLException {
        if (nilai == null || nilai.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, nilai.trim());
        }
    }
}
