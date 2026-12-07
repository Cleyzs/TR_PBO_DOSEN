package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;

/**
 * Query khusus Portal Mahasiswa.
 *
 * Sengaja tidak bergantung pada DAO milik anggota B atau C: semua JOIN
 * ditulis di sini dan hasilnya berupa array String sederhana, supaya
 * Portal Mahasiswa tetap jalan walau modul lain belum selesai.
 */
public class PortalDAO {

    /**
     * KST milik satu mahasiswa.
     *
     * Urutan kolom: tahunAjaran, semester, kodeMk, namaMk, sks, hurufKelas,
     * namaDosen, hari, jam, ruang, nilaiHuruf.
     */
    public List<String[]> findKst(String nim) throws SQLException {
        String sql = "SELECT p.tahun_ajaran, p.semester, mk.kode_mk, mk.nama_mk, mk.sks, "
                + "k.huruf_kelas, d.nama AS nama_dosen, k.hari, "
                + "CONCAT(IFNULL(TIME_FORMAT(k.jam_mulai, '%H:%i'), ''), '-', "
                + "IFNULL(TIME_FORMAT(k.jam_selesai, '%H:%i'), '')) AS jam, "
                + "k.kode_ruang, krs.nilai_huruf "
                + "FROM krs "
                + "JOIN kelas k ON krs.kelas_id = k.kelas_id "
                + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                + "JOIN dosen d ON k.kode_dosen = d.kode_dosen "
                + "JOIN periode p ON k.periode_id = p.periode_id "
                + "WHERE krs.nim = ? "
                + "ORDER BY p.tahun_ajaran DESC, p.semester DESC, mk.kode_mk";

        List<String[]> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new String[]{
                        rs.getString("tahun_ajaran"),
                        String.valueOf(rs.getInt("semester")),
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        String.valueOf(rs.getInt("sks")),
                        rs.getString("huruf_kelas"),
                        rs.getString("nama_dosen"),
                        rs.getString("hari"),
                        rs.getString("jam"),
                        rs.getString("kode_ruang"),
                        rs.getString("nilai_huruf") == null ? "" : rs.getString("nilai_huruf")
                    });
                }
            }
        }
        return hasil;
    }

    /**
     * Tugas dari kelas yang diikuti mahasiswa.
     *
     * Urutan kolom: tugasId, kodeMk, namaMk, judul, batasKumpul, status, nilaiTugas.
     * status "Sudah" kalau ada baris pengumpulan_tugas, selain itu "Belum".
     */
    public List<String[]> findTugas(String nim) throws SQLException {
        String sql = "SELECT t.tugas_id, mk.kode_mk, mk.nama_mk, t.judul, "
                + "DATE_FORMAT(t.batas_kumpul, '%Y-%m-%d %H:%i') AS batas, "
                + "CASE WHEN pt.pengumpulan_id IS NULL THEN 'Belum' ELSE 'Sudah' END AS status, "
                + "pt.nilai_tugas "
                + "FROM tugas t "
                + "JOIN kelas k ON t.kelas_id = k.kelas_id "
                + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                + "JOIN krs ON krs.kelas_id = k.kelas_id AND krs.nim = ? "
                + "LEFT JOIN pengumpulan_tugas pt "
                + "  ON pt.tugas_id = t.tugas_id AND pt.krs_id = krs.krs_id "
                + "ORDER BY t.batas_kumpul, t.tugas_id";

        List<String[]> hasil = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new String[]{
                        String.valueOf(rs.getInt("tugas_id")),
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        rs.getString("judul"),
                        rs.getString("batas"),
                        rs.getString("status"),
                        rs.getObject("nilai_tugas") == null
                                ? "" : String.valueOf(rs.getDouble("nilai_tugas"))
                    });
                }
            }
        }
        return hasil;
    }

    /**
     * Menyimpan atau memperbarui jawaban tugas milik mahasiswa.
     *
     * @return jumlah baris yang terpengaruh
     * @throws IllegalStateException kalau bukan peserta kelas atau batas lewat
     */
    public int kumpulkanTugas(String nim, int tugasId, String jawaban) throws SQLException {
        String sqlCari = "SELECT krs.krs_id, t.batas_kumpul "
                + "FROM tugas t "
                + "JOIN krs ON krs.kelas_id = t.kelas_id "
                + "WHERE t.tugas_id = ? AND krs.nim = ?";

        int krsId;
        LocalDateTime batas;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlCari)) {
            ps.setInt(1, tugasId);
            ps.setString(2, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("Anda bukan peserta kelas ini.");
                }
                krsId = rs.getInt("krs_id");
                Timestamp ts = rs.getTimestamp("batas_kumpul");
                batas = ts == null ? null : ts.toLocalDateTime();
            }
        }

        if (batas != null && LocalDateTime.now().isAfter(batas)) {
            throw new IllegalStateException("Batas pengumpulan sudah lewat.");
        }

        String sqlSimpan = "INSERT INTO pengumpulan_tugas (tugas_id, krs_id, tgl_kumpul, jawaban) "
                + "VALUES (?, ?, NOW(), ?) "
                + "ON DUPLICATE KEY UPDATE jawaban = VALUES(jawaban), tgl_kumpul = NOW()";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSimpan)) {
            ps.setInt(1, tugasId);
            ps.setInt(2, krsId);
            ps.setString(3, jawaban);
            return ps.executeUpdate();
        }
    }
}
