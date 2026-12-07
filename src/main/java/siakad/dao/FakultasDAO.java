package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Fakultas;

/**
 * Akses tabel fakultas.
 */
public class FakultasDAO {

    public List<Fakultas> findAll() throws SQLException {
        String sql = "SELECT fakultas_id, nama FROM fakultas ORDER BY fakultas_id";
        List<Fakultas> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Fakultas(rs.getInt("fakultas_id"), rs.getString("nama")));
            }
        }
        return hasil;
    }

    public int insert(Fakultas f) throws SQLException {
        String sql = "INSERT INTO fakultas (nama) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNama());
            return ps.executeUpdate();
        }
    }

    public int update(Fakultas f) throws SQLException {
        String sql = "UPDATE fakultas SET nama = ? WHERE fakultas_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNama());
            ps.setInt(2, f.getFakultasId());
            return ps.executeUpdate();
        }
    }

    public int delete(int fakultasId) throws SQLException {
        String sql = "DELETE FROM fakultas WHERE fakultas_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fakultasId);
            return ps.executeUpdate();
        }
    }
}
