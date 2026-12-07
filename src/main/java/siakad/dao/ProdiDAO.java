package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Prodi;
import siakad.util.ComboItem;

/**
 * Akses tabel prodi. findAll memakai JOIN supaya nama fakultas bisa
 * ditampilkan di tabel tanpa query tambahan per baris.
 */
public class ProdiDAO {

    public List<Prodi> findAll() throws SQLException {
        String sql = "SELECT p.prodi_id, p.fakultas_id, p.nama_prodi, f.nama AS nama_fakultas "
                + "FROM prodi p "
                + "JOIN fakultas f ON p.fakultas_id = f.fakultas_id "
                + "ORDER BY p.prodi_id";
        List<Prodi> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Prodi(
                        rs.getInt("prodi_id"),
                        rs.getInt("fakultas_id"),
                        rs.getString("nama_prodi"),
                        rs.getString("nama_fakultas")));
            }
        }
        return hasil;
    }

    public int insert(Prodi p) throws SQLException {
        String sql = "INSERT INTO prodi (fakultas_id, nama_prodi) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getFakultasId());
            ps.setString(2, p.getNamaProdi());
            return ps.executeUpdate();
        }
    }

    public int update(Prodi p) throws SQLException {
        String sql = "UPDATE prodi SET fakultas_id = ?, nama_prodi = ? WHERE prodi_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getFakultasId());
            ps.setString(2, p.getNamaProdi());
            ps.setInt(3, p.getProdiId());
            return ps.executeUpdate();
        }
    }

    public int delete(int prodiId) throws SQLException {
        String sql = "DELETE FROM prodi WHERE prodi_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, prodiId);
            return ps.executeUpdate();
        }
    }

    /** Isi combo fakultas: id = fakultas_id sebagai String. */
    public List<ComboItem> findFakultasOptions() throws SQLException {
        String sql = "SELECT fakultas_id, nama FROM fakultas ORDER BY nama";
        List<ComboItem> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new ComboItem(
                        String.valueOf(rs.getInt("fakultas_id")),
                        rs.getString("nama")));
            }
        }
        return hasil;
    }
}
