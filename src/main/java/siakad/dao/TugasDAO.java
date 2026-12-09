package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Tugas;
import siakad.util.ComboItem;

public class TugasDAO {

    public List<ComboItem> findKelasOptions(String role, String kodeDosen) throws SQLException {
        boolean isDosen = "dosen".equalsIgnoreCase(role);
        String sql = "SELECT k.kelas_id, k.kode_mk, k.huruf_kelas, mk.nama_mk, p.tahun_ajaran, p.semester "
                   + "FROM kelas k "
                   + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                   + "JOIN periode p ON k.periode_id = p.periode_id "
                   + (isDosen ? "WHERE k.kode_dosen = ? " : "")
                   + "ORDER BY p.periode_id DESC, k.kode_mk, k.huruf_kelas";

        List<ComboItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (isDosen) {
                ps.setString(1, kodeDosen);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = String.valueOf(rs.getInt("kelas_id"));
                    String label = rs.getString("kode_mk") + "-" + rs.getString("huruf_kelas")
                                 + " " + rs.getString("nama_mk")
                                 + " (" + rs.getString("tahun_ajaran") + "/" + rs.getInt("semester") + ")";
                    list.add(new ComboItem(id, label));
                }
            }
        }
        return list;
    }

    public List<Tugas> findByKelas(int kelasId) throws SQLException {
        String sql = "SELECT t.tugas_id, t.kelas_id, t.judul, t.deskripsi, t.tgl_dibuat, t.batas_kumpul, "
                   + "k.kode_mk, mk.nama_mk, k.huruf_kelas "
                   + "FROM tugas t "
                   + "JOIN kelas k ON t.kelas_id = k.kelas_id "
                   + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                   + "WHERE t.kelas_id = ? "
                   + "ORDER BY t.batas_kumpul ASC";

        List<Tugas> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp tsDibuat = rs.getTimestamp("tgl_dibuat");
                    Timestamp tsBatas = rs.getTimestamp("batas_kumpul");
                    Tugas t = new Tugas(
                        rs.getInt("tugas_id"),
                        rs.getInt("kelas_id"),
                        rs.getString("judul"),
                        rs.getString("deskripsi"),
                        tsDibuat != null ? tsDibuat.toLocalDateTime() : null,
                        tsBatas != null ? tsBatas.toLocalDateTime() : null
                    );
                    t.setKodeMk(rs.getString("kode_mk"));
                    t.setNamaMk(rs.getString("nama_mk"));
                    t.setHurufKelas(rs.getString("huruf_kelas"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    public int insert(Tugas t) throws SQLException {
        String sql = "INSERT INTO tugas (kelas_id, judul, deskripsi, batas_kumpul) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, t.getKelasId());
            ps.setString(2, t.getJudul());
            ps.setString(3, t.getDeskripsi());
            ps.setTimestamp(4, Timestamp.valueOf(t.getBatasKumpul()));
            return ps.executeUpdate();
        }
    }

    public int update(Tugas t) throws SQLException {
        String sql = "UPDATE tugas SET judul = ?, deskripsi = ?, batas_kumpul = ? WHERE tugas_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getJudul());
            ps.setString(2, t.getDeskripsi());
            ps.setTimestamp(3, Timestamp.valueOf(t.getBatasKumpul()));
            ps.setInt(4, t.getTugasId());
            return ps.executeUpdate();
        }
    }

    public int delete(int tugasId) throws SQLException {
        String sql = "DELETE FROM tugas WHERE tugas_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tugasId);
            return ps.executeUpdate();
        }
    }

    public List<String[]> findPeserta(int kelasId) throws SQLException {
        String sql = "SELECT m.nim, m.nama, krs.status_ambil "
                   + "FROM krs "
                   + "JOIN mahasiswa m ON krs.nim = m.nim "
                   + "WHERE krs.kelas_id = ? "
                   + "ORDER BY m.nim";
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("status_ambil")
                    });
                }
            }
        }
        return list;
    }

    public String findKodeDosenKelas(int kelasId) throws SQLException {
        String sql = "SELECT kode_dosen FROM kelas WHERE kelas_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("kode_dosen");
                }
                return null;
            }
        }
    }

    public List<String[]> findPengumpulan(int tugasId) throws SQLException {
        String sql = "SELECT pt.pengumpulan_id, m.nim, m.nama, "
                   + "DATE_FORMAT(pt.tgl_kumpul, '%Y-%m-%d %H:%i') AS tgl_kumpul, "
                   + "CASE WHEN pt.tgl_kumpul > t.batas_kumpul THEN 'Terlambat' ELSE 'Tepat waktu' END AS status, "
                   + "pt.nilai_tugas, pt.jawaban "
                   + "FROM pengumpulan_tugas pt "
                   + "JOIN tugas t ON pt.tugas_id = t.tugas_id "
                   + "JOIN krs ON pt.krs_id = krs.krs_id "
                   + "JOIN mahasiswa m ON krs.nim = m.nim "
                   + "WHERE pt.tugas_id = ? "
                   + "ORDER BY pt.tgl_kumpul ASC";

        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tugasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object nilaiObj = rs.getObject("nilai_tugas");
                    String nilaiStr = (nilaiObj == null) ? "-" : nilaiObj.toString();
                    list.add(new String[]{
                        String.valueOf(rs.getInt("pengumpulan_id")),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("tgl_kumpul"),
                        rs.getString("status"),
                        nilaiStr,
                        rs.getString("jawaban")
                    });
                }
            }
        }
        return list;
    }

    public List<String[]> findBelumMengumpulkan(int tugasId) throws SQLException {
        String sql = "SELECT m.nim, m.nama "
                   + "FROM tugas t "
                   + "JOIN krs ON krs.kelas_id = t.kelas_id "
                   + "JOIN mahasiswa m ON krs.nim = m.nim "
                   + "LEFT JOIN pengumpulan_tugas pt ON pt.tugas_id = t.tugas_id AND pt.krs_id = krs.krs_id "
                   + "WHERE t.tugas_id = ? AND pt.pengumpulan_id IS NULL "
                   + "ORDER BY m.nim ASC";

        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tugasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("nim"),
                        rs.getString("nama")
                    });
                }
            }
        }
        return list;
    }

    public int updateNilaiTugas(int pengumpulanId, Double nilai) throws SQLException {
        String sql = "UPDATE pengumpulan_tugas SET nilai_tugas = ? WHERE pengumpulan_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (nilai == null) {
                ps.setNull(1, Types.DECIMAL);
            } else {
                ps.setDouble(1, nilai);
            }
            ps.setInt(2, pengumpulanId);
            return ps.executeUpdate();
        }
    }
}