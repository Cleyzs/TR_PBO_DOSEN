package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Ruang;

/**
 * Akses tabel ruang.
 */
public class RuangDAO {

    public List<Ruang> findAll() throws SQLException {
        String sql = "SELECT kode_ruang, kapasitas FROM ruang ORDER BY kode_ruang";
        List<Ruang> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Ruang(rs.getString("kode_ruang"), rs.getInt("kapasitas")));
            }
        }
        return hasil;
    }

    /** Insert; kode duplikat akan menghasilkan SQLState 23000. */
    public int insert(Ruang r) throws SQLException {
        String sql = "INSERT INTO ruang (kode_ruang, kapasitas) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getKodeRuang());
            ps.setInt(2, r.getKapasitas());
            return ps.executeUpdate();
        }
    }

    /** Hanya kapasitas yang boleh diubah; kode ruang adalah primary key. */
    public int update(Ruang r) throws SQLException {
        String sql = "UPDATE ruang SET kapasitas = ? WHERE kode_ruang = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getKapasitas());
            ps.setString(2, r.getKodeRuang());
            return ps.executeUpdate();
        }
    }

    public int delete(String kodeRuang) throws SQLException {
        String sql = "DELETE FROM ruang WHERE kode_ruang = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeRuang);
            return ps.executeUpdate();
        }
    }
}
