package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Kelas;
import siakad.util.ComboItem;

public class KelasDAO {

    private static final String SELECT_JOIN =
            "SELECT k.kelas_id, k.kode_mk, k.huruf_kelas, k.periode_id, k.kode_dosen, k.kode_ruang, k.hari, "
            + "k.jam_mulai, k.jam_selesai, k.kapasitas, k.jml_pertemuan, "
            + "mk.nama_mk, d.nama AS nama_dosen, p.tahun_ajaran, p.semester "
            + "FROM kelas k JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
            + "JOIN dosen d ON k.kode_dosen = d.kode_dosen "
            + "JOIN periode p ON k.periode_id = p.periode_id ";
    private static final String ORDER = "ORDER BY k.periode_id DESC, k.kode_mk, k.huruf_kelas";

    private Kelas map(ResultSet rs) throws SQLException {
        Kelas k = new Kelas();
        k.setKelasId(rs.getInt("kelas_id"));
        k.setKodeMk(rs.getString("kode_mk"));
        k.setHurufKelas(rs.getString("huruf_kelas"));
        k.setPeriodeId(rs.getInt("periode_id"));
        k.setKodeDosen(rs.getString("kode_dosen"));
        k.setKodeRuang(rs.getString("kode_ruang"));
        k.setHari(rs.getString("hari"));
        k.setJamMulai(rs.getTime("jam_mulai").toLocalTime());
        k.setJamSelesai(rs.getTime("jam_selesai").toLocalTime());
        k.setKapasitas(rs.getInt("kapasitas"));
        k.setJmlPertemuan(rs.getInt("jml_pertemuan"));
        k.setNamaMk(rs.getString("nama_mk"));
        k.setNamaDosen(rs.getString("nama_dosen"));
        k.setTahunAjaran(rs.getString("tahun_ajaran"));
        k.setSemester(rs.getInt("semester"));
        return k;
    }

    public List<Kelas> findAll() throws SQLException {
        List<Kelas> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_JOIN + ORDER);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Kelas> findByPeriode(int periodeId) throws SQLException {
        List<Kelas> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_JOIN + "WHERE k.periode_id = ? " + ORDER)) {
            ps.setInt(1, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Kelas k) throws SQLException {
        String sql = "INSERT INTO kelas (kode_mk, huruf_kelas, periode_id, kode_dosen, kode_ruang, hari, "
                + "jam_mulai, jam_selesai, kapasitas, jml_pertemuan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKodeMk());
            ps.setString(2, k.getHurufKelas());
            ps.setInt(3, k.getPeriodeId());
            ps.setString(4, k.getKodeDosen());
            if (k.getKodeRuang() == null) ps.setNull(5, Types.VARCHAR);
            else ps.setString(5, k.getKodeRuang());
            ps.setString(6, k.getHari());
            ps.setTime(7, Time.valueOf(k.getJamMulai()));
            ps.setTime(8, Time.valueOf(k.getJamSelesai()));
            ps.setInt(9, k.getKapasitas());
            ps.setInt(10, k.getJmlPertemuan());
            return ps.executeUpdate();
        }
    }

    public int update(Kelas k) throws SQLException {
        String sql = "UPDATE kelas SET kode_mk = ?, huruf_kelas = ?, periode_id = ?, kode_dosen = ?, "
                + "kode_ruang = ?, hari = ?, jam_mulai = ?, jam_selesai = ?, kapasitas = ?, jml_pertemuan = ? "
                + "WHERE kelas_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKodeMk());
            ps.setString(2, k.getHurufKelas());
            ps.setInt(3, k.getPeriodeId());
            ps.setString(4, k.getKodeDosen());
            if (k.getKodeRuang() == null) ps.setNull(5, Types.VARCHAR);
            else ps.setString(5, k.getKodeRuang());
            ps.setString(6, k.getHari());
            ps.setTime(7, Time.valueOf(k.getJamMulai()));
            ps.setTime(8, Time.valueOf(k.getJamSelesai()));
            ps.setInt(9, k.getKapasitas());
            ps.setInt(10, k.getJmlPertemuan());
            ps.setInt(11, k.getKelasId());
            return ps.executeUpdate();
        }
    }

    public int delete(int kelasId) throws SQLException {
        String sql = "DELETE FROM kelas WHERE kelas_id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kelasId);
            return ps.executeUpdate();
        }
    }

    public boolean isBentrok(int periodeId, String hari, String jamMulai, String jamSelesai,
                             String kodeRuang, String kodeDosen, int excludeKelasId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kelas WHERE periode_id = ? AND hari = ? "
                + "AND (kode_ruang = ? OR kode_dosen = ?) AND jam_mulai < ? AND jam_selesai > ? AND kelas_id <> ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, periodeId);
            ps.setString(2, hari);
            if (kodeRuang == null) ps.setNull(3, Types.VARCHAR);
            else ps.setString(3, kodeRuang);
            ps.setString(4, kodeDosen);
            ps.setTime(5, Time.valueOf(LocalTime.parse(jamSelesai)));
            ps.setTime(6, Time.valueOf(LocalTime.parse(jamMulai)));
            ps.setInt(7, excludeKelasId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<ComboItem> options(String sql, String idCol, java.util.function.Function<ResultSet, String> label)
            throws SQLException {
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new ComboItem(rs.getString(idCol), label.apply(rs)));
        }
        return list;
    }

    private static String str(ResultSet rs, String col) {
        try { return rs.getString(col); } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<ComboItem> findMkOptions() throws SQLException {
        return options("SELECT kode_mk, nama_mk FROM matakuliah ORDER BY kode_mk", "kode_mk",
                rs -> str(rs, "kode_mk") + " - " + str(rs, "nama_mk"));
    }

    public List<ComboItem> findDosenOptions() throws SQLException {
        return options("SELECT kode_dosen, nama FROM dosen ORDER BY kode_dosen", "kode_dosen",
                rs -> str(rs, "kode_dosen") + " - " + str(rs, "nama"));
    }

    public List<ComboItem> findPeriodeOptions() throws SQLException {
        return options("SELECT periode_id, tahun_ajaran, semester, aktif FROM periode ORDER BY periode_id DESC",
                "periode_id",
                rs -> {
                    try {
                        return rs.getString("tahun_ajaran") + " / " + rs.getInt("semester")
                                + (rs.getBoolean("aktif") ? " (aktif)" : "");
                    } catch (SQLException e) { throw new RuntimeException(e); }
                });
    }

    public List<ComboItem> findRuangOptions() throws SQLException {
        return options("SELECT kode_ruang, kapasitas FROM ruang ORDER BY kode_ruang", "kode_ruang",
                rs -> {
                    try {
                        return rs.getString("kode_ruang") + " (kap. " + rs.getInt("kapasitas") + ")";
                    } catch (SQLException e) { throw new RuntimeException(e); }
                });
    }
}
