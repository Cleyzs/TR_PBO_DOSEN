package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Dosen;

public class DosenDAO {

    public List<Dosen> findAll() throws SQLException {
        String sql = "SELECT kode_dosen, nama, tipe FROM dosen ORDER BY kode_dosen";
        List<Dosen> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Dosen(rs.getString("kode_dosen"), rs.getString("nama"), rs.getString("tipe")));
            }
        }
        return list;
    }

    public int insert(Dosen d) throws SQLException {
        String sql = "INSERT INTO dosen (kode_dosen, nama, tipe) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getKodeDosen());
            ps.setString(2, d.getNama());
            ps.setString(3, d.getTipe());
            return ps.executeUpdate();
        }
    }

    public int update(Dosen d) throws SQLException {
        String sql = "UPDATE dosen SET nama = ?, tipe = ? WHERE kode_dosen = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getNama());
            ps.setString(2, d.getTipe());
            ps.setString(3, d.getKodeDosen());
            return ps.executeUpdate();
        }
    }

    public int delete(String kodeDosen) throws SQLException {
        String sql = "DELETE FROM dosen WHERE kode_dosen = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeDosen);
            return ps.executeUpdate();
        }
    }

    public List<Dosen> findAll() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
