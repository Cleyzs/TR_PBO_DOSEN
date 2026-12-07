package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Periode;

/**
 * Akses tabel periode.
 *
 * Method setAktif memakai transaksi: mematikan semua periode lalu
 * menyalakan satu periode. Kalau periode yang diminta tidak ada,
 * perubahan dibatalkan (rollback) supaya tidak ada kondisi
 * "tidak ada periode aktif sama sekali".
 */
public class PeriodeDAO {

    public List<Periode> findAll() throws SQLException {
        String sql = "SELECT periode_id, tahun_ajaran, semester, reg_mulai, reg_selesai, aktif "
                + "FROM periode ORDER BY tahun_ajaran DESC, semester DESC";
        List<Periode> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(baca(rs));
            }
        }
        return hasil;
    }

    /** Periode yang aktif; null kalau tidak ada. */
    public Periode findAktif() throws SQLException {
        String sql = "SELECT periode_id, tahun_ajaran, semester, reg_mulai, reg_selesai, aktif "
                + "FROM periode WHERE aktif = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return baca(rs);
            }
        }
        return null;
    }

    /** Insert selalu dengan aktif = 0; periode aktif hanya diatur lewat setAktif. */
    public int insert(Periode p) throws SQLException {
        String sql = "INSERT INTO periode (tahun_ajaran, semester, reg_mulai, reg_selesai, aktif) "
                + "VALUES (?, ?, ?, ?, 0)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTahunAjaran());
            ps.setInt(2, p.getSemester());
            isiWaktu(ps, 3, p.getRegMulai());
            isiWaktu(ps, 4, p.getRegSelesai());
            return ps.executeUpdate();
        }
    }

    public int update(Periode p) throws SQLException {
        String sql = "UPDATE periode SET tahun_ajaran = ?, semester = ?, "
                + "reg_mulai = ?, reg_selesai = ? WHERE periode_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTahunAjaran());
            ps.setInt(2, p.getSemester());
            isiWaktu(ps, 3, p.getRegMulai());
            isiWaktu(ps, 4, p.getRegSelesai());
            ps.setInt(5, p.getPeriodeId());
            return ps.executeUpdate();
        }
    }

    public int delete(int periodeId) throws SQLException {
        String sql = "DELETE FROM periode WHERE periode_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, periodeId);
            return ps.executeUpdate();
        }
    }

    /**
     * Menjadikan satu periode aktif dan mematikan yang lain dalam satu transaksi.
     *
     * @throws SQLException kalau periode tidak ditemukan (setelah rollback)
     */
    public void setAktif(int periodeId) throws SQLException {
        String sqlMatikan = "UPDATE periode SET aktif = 0";
        String sqlNyalakan = "UPDATE periode SET aktif = 1 WHERE periode_id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlMatikan)) {
                ps.executeUpdate();
            }

            int baris;
            try (PreparedStatement ps = conn.prepareStatement(sqlNyalakan)) {
                ps.setInt(1, periodeId);
                baris = ps.executeUpdate();
            }

            if (baris == 0) {
                conn.rollback();
                throw new SQLException("Periode tidak ditemukan.");
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    // rollback gagal, error asli tetap dilempar
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    // koneksi sudah tidak terpakai
                }
            }
        }
    }

    private Periode baca(ResultSet rs) throws SQLException {
        Timestamp mulai = rs.getTimestamp("reg_mulai");
        Timestamp selesai = rs.getTimestamp("reg_selesai");
        return new Periode(
                rs.getInt("periode_id"),
                rs.getString("tahun_ajaran"),
                rs.getInt("semester"),
                mulai == null ? null : mulai.toLocalDateTime(),
                selesai == null ? null : selesai.toLocalDateTime(),
                rs.getInt("aktif") == 1);
    }

    private void isiWaktu(PreparedStatement ps, int index, LocalDateTime nilai) throws SQLException {
        if (nilai == null) {
            ps.setNull(index, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(index, Timestamp.valueOf(nilai));
        }
    }
}
