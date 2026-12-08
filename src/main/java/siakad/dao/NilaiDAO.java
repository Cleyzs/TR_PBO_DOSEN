package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.util.ComboItem;

public class NilaiDAO {

    public List<ComboItem> findKelasOptions(String role, String kodeDosen) throws SQLException {
        boolean dosen = "dosen".equals(role);
        String sql = "SELECT k.kelas_id, k.kode_mk, k.huruf_kelas, mk.nama_mk, p.tahun_ajaran, p.semester "
                + "FROM kelas k JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                + "JOIN periode p ON k.periode_id = p.periode_id "
                + (dosen ? "WHERE k.kode_dosen = ? " : "WHERE p.aktif = 1 ")
                + "ORDER BY k.kode_mk, k.huruf_kelas";
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (dosen) ps.setString(1, kodeDosen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String label = rs.getString("kode_mk") + "-" + rs.getString("huruf_kelas") + " "
                            + rs.getString("nama_mk") + " (" + rs.getString("tahun_ajaran") + "/"
                            + rs.getInt("semester") + ")";
                    list.add(new ComboItem(String.valueOf(rs.getInt("kelas_id")), label));
                }
            }
        }
        return list;
    }

    public List<String[]> findPesertaByKelas(int kelasId) throws SQLException {
        String sql = "SELECT krs.krs_id, m.nim, m.nama, krs.status_ambil, COALESCE(krs.nilai_huruf, '-') AS nilai "
                + "FROM krs JOIN mahasiswa m ON krs.nim = m.nim WHERE krs.kelas_id = ? ORDER BY m.nim";
        List<String[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{String.valueOf(rs.getInt("krs_id")), rs.getString("nim"),
                        rs.getString("nama"), rs.getString("status_ambil"), rs.getString("nilai")});
                }
            }
        }
        return list;
    }

    public List<ComboItem> findSkalaNilaiOptions() throws SQLException {
        String sql = "SELECT nilai_huruf FROM skala_nilai ORDER BY bobot DESC";
        List<ComboItem> list = new ArrayList<>();
        list.add(new ComboItem("", "(kosongkan)"));
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new ComboItem(rs.getString(1), rs.getString(1)));
        }
        return list;
    }

    public int updateNilai(int krsId, int kelasId, String nilaiHuruf) throws SQLException {
        String sql = "UPDATE krs SET nilai_huruf = ? WHERE krs_id = ? AND kelas_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (nilaiHuruf == null || nilaiHuruf.trim().isEmpty()) ps.setNull(1, Types.VARCHAR);
            else ps.setString(1, nilaiHuruf);
            ps.setInt(2, krsId);
            ps.setInt(3, kelasId);
            return ps.executeUpdate();
        }
    }

    public String findKodeDosenKelas(int kelasId) throws SQLException {
        String sql = "SELECT kode_dosen FROM kelas WHERE kelas_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public List<String[]> findNilaiByNim(String nim) throws SQLException {
        return findNilaiByNim(nim, 0);
    }

    public List<String[]> findNilaiByNim(String nim, int periodeId) throws SQLException {
        String sql = "SELECT p.tahun_ajaran, p.semester, mk.kode_mk, mk.nama_mk, mk.sks, "
                + "COALESCE(krs.nilai_huruf, '-') AS nilai "
                + "FROM krs JOIN kelas k ON krs.kelas_id = k.kelas_id "
                + "JOIN periode p ON k.periode_id = p.periode_id "
                + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk WHERE krs.nim = ? "
                + (periodeId > 0 ? "AND k.periode_id = ? " : "")
                + "ORDER BY p.periode_id, mk.kode_mk";
        List<String[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nim);
            if (periodeId > 0) ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{rs.getString("tahun_ajaran"), String.valueOf(rs.getInt("semester")),
                        rs.getString("kode_mk"), rs.getString("nama_mk"), String.valueOf(rs.getInt("sks")),
                        rs.getString("nilai")});
                }
            }
        }
        return list;
    }

    // ---- B6 Rekap Studi: IPS dan IPK dihitung, tidak disimpan ----

    private static final String HITUNG = "SELECT SUM(mk.sks * sn.bobot) / SUM(mk.sks) FROM krs "
            + "JOIN kelas k ON krs.kelas_id = k.kelas_id "
            + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
            + "JOIN skala_nilai sn ON krs.nilai_huruf = sn.nilai_huruf WHERE krs.nim = ? ";

    public double hitungIps(String nim, int periodeId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(HITUNG + "AND k.periode_id = ?")) {
            ps.setString(1, nim);
            ps.setInt(2, periodeId);
            return readDouble(ps);
        }
    }

    public double hitungIpk(String nim) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(HITUNG)) {
            ps.setString(1, nim);
            return readDouble(ps);
        }
    }

    private double readDouble(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return 0;
            double v = rs.getDouble(1);
            return rs.wasNull() ? 0 : v;
        }
    }

    public List<ComboItem> findMahasiswaOptions() throws SQLException {
        String sql = "SELECT nim, nama FROM mahasiswa ORDER BY nim";
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new ComboItem(rs.getString("nim"), rs.getString("nim") + " - " + rs.getString("nama")));
        }
        return list;
    }
}
