package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.MataKuliah;

public class MataKuliahDAO {

    public List<MataKuliah> findAll() throws SQLException {
        String sql = "SELECT kode_mk, nama_mk, sks FROM matakuliah ORDER BY kode_mk";
        List<MataKuliah> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MataKuliah(rs.getString("kode_mk"), rs.getString("nama_mk"), rs.getInt("sks")));
            }
        }
        return list;
    }

    public int insert(MataKuliah m) throws SQLException {
        String sql = "INSERT INTO matakuliah (kode_mk, nama_mk, sks) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getKodeMk());
            ps.setString(2, m.getNamaMk());
            ps.setInt(3, m.getSks());
            return ps.executeUpdate();
        }
    }

    public int update(MataKuliah m) throws SQLException {
        String sql = "UPDATE matakuliah SET nama_mk = ?, sks = ? WHERE kode_mk = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMk());
            ps.setInt(2, m.getSks());
            ps.setString(3, m.getKodeMk());
            return ps.executeUpdate();
        }
    }

    public int delete(String kodeMk) throws SQLException {
        String sql = "DELETE FROM matakuliah WHERE kode_mk = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeMk);
            return ps.executeUpdate();
        }
    }
}
