package siakad.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.KelasTersedia;
import siakad.model.KstRow;
import siakad.util.ComboItem;

public class KstDAO {
    private static final int MAX_SKS = 20;

    public int findPeriodeAktifId() throws SQLException {
        String sql = "SELECT periode_id FROM periode WHERE aktif = 1 LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("periode_id");
            }
            return -1;
        }
    }

    public String findPeriodeAktifLabel() throws SQLException {
        String sql = "SELECT tahun_ajaran, semester FROM periode WHERE aktif = 1 LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("tahun_ajaran") + " / Semester " + rs.getInt("semester");
            }
            return "Tidak ada periode aktif";
        }
    }

    public List<KelasTersedia> findKelasTersedia(int periodeId) throws SQLException {
        String sql = "SELECT k.kelas_id, k.kode_mk, mk.nama_mk, mk.sks, k.huruf_kelas, "
                   + "d.nama AS nama_dosen, k.kode_ruang, k.hari, "
                   + "CONCAT(TIME_FORMAT(k.jam_mulai, '%H:%i'), '-', TIME_FORMAT(k.jam_selesai, '%H:%i')) AS jam, "
                   + "k.kapasitas, COUNT(krs.krs_id) AS terisi "
                   + "FROM kelas k "
                   + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                   + "JOIN dosen d ON k.kode_dosen = d.kode_dosen "
                   + "LEFT JOIN krs ON k.kelas_id = krs.kelas_id "
                   + "WHERE k.periode_id = ? "
                   + "GROUP BY k.kelas_id, k.kode_mk, mk.nama_mk, mk.sks, k.huruf_kelas, "
                   + "d.nama, k.kode_ruang, k.hari, k.jam_mulai, k.jam_selesai, k.kapasitas "
                   + "ORDER BY k.kode_mk, k.huruf_kelas";

        List<KelasTersedia> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KelasTersedia(
                        rs.getInt("kelas_id"),
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        rs.getInt("sks"),
                        rs.getString("huruf_kelas"),
                        rs.getString("nama_dosen"),
                        rs.getString("kode_ruang"),
                        rs.getString("hari"),
                        rs.getString("jam"),
                        rs.getInt("kapasitas"),
                        rs.getInt("terisi")
                    ));
                }
            }
        }
        return list;
    }

    public List<KstRow> findByNim(String nim, int periodeId) throws SQLException {
        String sql = "SELECT krs.krs_id, p.tahun_ajaran, p.semester, k.kode_mk, mk.nama_mk, mk.sks, "
                   + "k.huruf_kelas, d.nama AS nama_dosen, k.hari, "
                   + "CONCAT(TIME_FORMAT(k.jam_mulai, '%H:%i'), '-', TIME_FORMAT(k.jam_selesai, '%H:%i')) AS jam, "
                   + "krs.status_ambil, krs.nilai_huruf "
                   + "FROM krs "
                   + "JOIN kelas k ON krs.kelas_id = k.kelas_id "
                   + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                   + "JOIN dosen d ON k.kode_dosen = d.kode_dosen "
                   + "JOIN periode p ON k.periode_id = p.periode_id "
                   + "WHERE krs.nim = ? AND k.periode_id = ? "
                   + "ORDER BY k.kode_mk";

        List<KstRow> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KstRow(
                        rs.getInt("krs_id"),
                        rs.getString("tahun_ajaran"),
                        rs.getInt("semester"),
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        rs.getInt("sks"),
                        rs.getString("huruf_kelas"),
                        rs.getString("nama_dosen"),
                        rs.getString("hari"),
                        rs.getString("jam"),
                        rs.getString("status_ambil"),
                        rs.getString("nilai_huruf")
                    ));
                }
            }
        }
        return list;
    }

    public int hitungTotalSks(String nim, int periodeId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return hitungTotalSks(conn, nim, periodeId);
        }
    }

    private int hitungTotalSks(Connection conn, String nim, int periodeId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(mk.sks), 0) AS total_sks "
                   + "FROM krs "
                   + "JOIN kelas k ON krs.kelas_id = k.kelas_id "
                   + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                   + "WHERE krs.nim = ? AND k.periode_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_sks");
                }
                return 0;
            }
        }
    }

    public List<ComboItem> findMahasiswaOptions() throws SQLException {
        String sql = "SELECT nim, nama FROM mahasiswa ORDER BY nim";
        List<ComboItem> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String nim = rs.getString("nim");
                String nama = rs.getString("nama");
                list.add(new ComboItem(nim, nim + " - " + nama));
            }
        }
        return list;
    }

    public int batalkanKst(int krsId, String nim) throws SQLException, KstException {
        String cekSql = "SELECT nilai_huruf FROM krs WHERE krs_id = ? AND nim = ?";
        String delSql = "DELETE FROM krs WHERE krs_id = ? AND nim = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                psCek.setInt(1, krsId);
                psCek.setString(2, nim);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        throw new KstException("Data KST tidak ditemukan.");
                    }
                    if (rs.getString("nilai_huruf") != null) {
                        throw new KstException("KST yang sudah dinilai tidak dapat dibatalkan.");
                    }
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement(delSql)) {
                psDel.setInt(1, krsId);
                psDel.setString(2, nim);
                return psDel.executeUpdate();
            }
        }
    }

    public int tambahKst(String nim, int kelasId) throws SQLException, KstException {
        Connection conn = null;
        try {
            // Langkah 1: Buka koneksi dan matikan auto-commit
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Langkah 2: Kunci baris kelas dengan FOR UPDATE sebelum menghitung kuota
            int kapasitas;
            int periodeKelasId;
            String kodeMk;
            String hariBaru;
            Time jamMulaiBaru;
            Time jamSelesaiBaru;
            int sksBaru;

            String sqlLock = "SELECT k.kapasitas, k.periode_id, k.kode_mk, k.hari, "
                           + "k.jam_mulai, k.jam_selesai, mk.sks "
                           + "FROM kelas k JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                           + "WHERE k.kelas_id = ? FOR UPDATE";
            try (PreparedStatement psLock = conn.prepareStatement(sqlLock)) {
                psLock.setInt(1, kelasId);
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new KstException("Kelas tidak ditemukan.");
                    }
                    kapasitas = rs.getInt("kapasitas");
                    periodeKelasId = rs.getInt("periode_id");
                    kodeMk = rs.getString("kode_mk");
                    hariBaru = rs.getString("hari");
                    jamMulaiBaru = rs.getTime("jam_mulai");
                    jamSelesaiBaru = rs.getTime("jam_selesai");
                    sksBaru = rs.getInt("sks");
                }
            }

            // Langkah 3: Periode kelas harus sama dengan periode aktif
            int periodeAktifId = -1;
            String sqlPeriode = "SELECT periode_id FROM periode WHERE aktif = 1 LIMIT 1";
            try (PreparedStatement psPer = conn.prepareStatement(sqlPeriode);
                 ResultSet rsPer = psPer.executeQuery()) {
                if (rsPer.next()) {
                    periodeAktifId = rsPer.getInt("periode_id");
                }
            }
            if (periodeKelasId != periodeAktifId) {
                throw new KstException("Kelas ini bukan pada periode kuliah yang aktif.");
            }

            // Langkah 4: Cek duplikat mata kuliah pada periode yang sama
            String sqlDup = "SELECT COUNT(*) FROM krs JOIN kelas ON krs.kelas_id = kelas.kelas_id "
                          + "WHERE krs.nim = ? AND kelas.kode_mk = ? AND kelas.periode_id = ?";
            try (PreparedStatement psDup = conn.prepareStatement(sqlDup)) {
                psDup.setString(1, nim);
                psDup.setString(2, kodeMk);
                psDup.setInt(3, periodeAktifId);
                try (ResultSet rsDup = psDup.executeQuery()) {
                    if (rsDup.next() && rsDup.getInt(1) > 0) {
                        throw new KstException("Mahasiswa sudah mengambil mata kuliah ini pada periode ini.");
                    }
                }
            }

            // Validasi Tambahan C9 (Batas SKS, Prasyarat, Bentrok Jadwal)
            validasiBatasSks(conn, nim, periodeAktifId, sksBaru);
            validasiPrasyarat(conn, nim, kodeMk);
            validasiBentrokJadwal(conn, nim, periodeAktifId, hariBaru, jamMulaiBaru, jamSelesaiBaru);

            // Langkah 5: Insert baris KST
            String sqlIns = "INSERT INTO krs (nim, kelas_id, status_ambil) VALUES (?, ?, 'B')";
            try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                psIns.setString(1, nim);
                psIns.setInt(2, kelasId);
                psIns.executeUpdate();
            }

            // Langkah 6: Hitung ulang terisi dan sisa kuota
            int terisi = 0;
            String sqlCount = "SELECT COUNT(*) FROM krs WHERE kelas_id = ?";
            try (PreparedStatement psCnt = conn.prepareStatement(sqlCount)) {
                psCnt.setInt(1, kelasId);
                try (ResultSet rsCnt = psCnt.executeQuery()) {
                    if (rsCnt.next()) {
                        terisi = rsCnt.getInt(1);
                    }
                }
            }

            // Langkah 7: Commit jika sisa >= 0, rollback jika sisa < 0
            int sisa = kapasitas - terisi;
            if (sisa < 0) {
                conn.rollback();
                throw new KstException("Kelas penuh.");
            }

            conn.commit();
            return 1;

        } catch (SQLException | KstException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
                try {
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    // --- Method Pendukung Validasi Tambahan C9 ---

    private void validasiBatasSks(Connection conn, String nim, int periodeId, int sksBaru)
            throws SQLException, KstException {
        int totalSaatIni = hitungTotalSks(conn, nim, periodeId);
        if (totalSaatIni + sksBaru > MAX_SKS) {
            throw new KstException("Total SKS melebihi batas " + MAX_SKS + ".");
        }
    }

    private void validasiPrasyarat(Connection conn, String nim, String kodeMk)
            throws SQLException, KstException {
        String sqlPra = "SELECT kode_mk_prasyarat FROM prasyarat WHERE kode_mk = ?";
        String sqlLulus = "SELECT COUNT(*) FROM krs JOIN kelas k ON krs.kelas_id = k.kelas_id "
                        + "WHERE krs.nim = ? AND k.kode_mk = ? "
                        + "AND krs.nilai_huruf IS NOT NULL AND krs.nilai_huruf <> 'E'";

        List<String> belumTerpenuhi = new ArrayList<>();
        try (PreparedStatement psPra = conn.prepareStatement(sqlPra)) {
            psPra.setString(1, kodeMk);
            try (ResultSet rsPra = psPra.executeQuery()) {
                while (rsPra.next()) {
                    String mkPra = rsPra.getString("kode_mk_prasyarat");
                    try (PreparedStatement psLulus = conn.prepareStatement(sqlLulus)) {
                        psLulus.setString(1, nim);
                        psLulus.setString(2, mkPra);
                        try (ResultSet rsLulus = psLulus.executeQuery()) {
                            if (!rsLulus.next() || rsLulus.getInt(1) == 0) {
                                belumTerpenuhi.add(mkPra);
                            }
                        }
                    }
                }
            }
        }
        if (!belumTerpenuhi.isEmpty()) {
            throw new KstException("Prasyarat belum terpenuhi: " + String.join(", ", belumTerpenuhi) + ".");
        }
    }

    private void validasiBentrokJadwal(Connection conn, String nim, int periodeId,
                                       String hariBaru, Time jamMulaiBaru, Time jamSelesaiBaru)
            throws SQLException, KstException {
        if (hariBaru == null || jamMulaiBaru == null || jamSelesaiBaru == null) {
            return;
        }
        String sqlJadwal = "SELECT mk.nama_mk, k.hari, k.jam_mulai, k.jam_selesai "
                         + "FROM krs JOIN kelas k ON krs.kelas_id = k.kelas_id "
                         + "JOIN matakuliah mk ON k.kode_mk = mk.kode_mk "
                         + "WHERE krs.nim = ? AND k.periode_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlJadwal)) {
            ps.setString(1, nim);
            ps.setInt(2, periodeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String hariLama = rs.getString("hari");
                    Time mulaiLama = rs.getTime("jam_mulai");
                    Time selesaiLama = rs.getTime("jam_selesai");
                    if (hariLama != null && hariLama.equalsIgnoreCase(hariBaru)
                            && mulaiLama != null && selesaiLama != null) {
                        boolean bentrok = mulaiLama.before(jamSelesaiBaru) && selesaiLama.after(jamMulaiBaru);
                        if (bentrok) {
                            throw new KstException("Jadwal bentrok dengan " + rs.getString("nama_mk") + ".");
                        }
                    }
                }
            }
        }
    }
}