package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;

public class PortalDosenDAO {

    public List<String[]> findKelasDiampu(String kodeDosen) throws SQLException {
        String sql = "SELECT k.kelas_id, k.kode_mk, mk.nama_mk, k.huruf_kelas, k.hari, "
                + "TIME_FORMAT(k.jam_mulai, '%H:%i') AS jm, TIME_FORMAT(k.jam_selesai, '%H:%i') AS js, "
                + "COALESCE(k.kode_ruang, '-') AS ruang, COUNT(krs.krs_id) AS terisi, k.kapasitas, "
                + "p.tahun_ajaran, p.semester "
                + "FROM kelas k JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                + "JOIN periode p ON k.periode_id = p.periode_id "
                + "LEFT JOIN krs ON krs.kelas_id = k.kelas_id WHERE k.kode_dosen = ? "
                + "GROUP BY k.kelas_id, k.kode_mk, mk.nama_mk, k.huruf_kelas, k.hari, k.jam_mulai, k.jam_selesai, "
                + "k.kode_ruang, k.kapasitas, p.tahun_ajaran, p.semester ORDER BY k.kelas_id";
        List<String[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kodeDosen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{String.valueOf(rs.getInt("kelas_id")), rs.getString("kode_mk"),
                        rs.getString("nama_mk"), rs.getString("huruf_kelas"), rs.getString("hari"),
                        rs.getString("jm") + "-" + rs.getString("js"), rs.getString("ruang"),
                        String.valueOf(rs.getInt("terisi")), String.valueOf(rs.getInt("kapasitas")),
                        rs.getString("tahun_ajaran") + "/" + rs.getInt("semester")});
                }
            }
        }
        return list;
    }

    public List<String[]> findPeserta(int kelasId) throws SQLException {
        String sql = "SELECT m.nim, m.nama, krs.status_ambil, COALESCE(krs.nilai_huruf, '-') AS nilai "
                + "FROM krs JOIN mahasiswa m ON krs.nim = m.nim WHERE krs.kelas_id = ? ORDER BY m.nim";
        List<String[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{rs.getString("nim"), rs.getString("nama"),
                        rs.getString("status_ambil"), rs.getString("nilai")});
                }
            }
        }
        return list;
    }
}
