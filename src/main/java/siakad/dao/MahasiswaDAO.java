package siakad.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import siakad.db.DatabaseConnection;
import siakad.model.Mahasiswa;
import siakad.util.ComboItem;

public class MahasiswaDAO {

    public List<Mahasiswa> findAll() throws SQLException {
        String sql = "SELECT m.nim, m.nama, m.tempat_lahir, m.tgl_lahir, m.nik, m.no_kk, m.no_hp, m.email, "
                + "m.no_rekening, m.bank, m.prodi_id, m.kode_dosen_wali, p.nama_prodi, d.nama AS nama_dosen_wali "
                + "FROM mahasiswa m JOIN prodi p ON m.prodi_id = p.prodi_id "
                + "LEFT JOIN dosen d ON m.kode_dosen_wali = d.kode_dosen ORDER BY m.nim";
        List<Mahasiswa> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mahasiswa m = new Mahasiswa();
                m.setNim(rs.getString("nim"));
                m.setNama(rs.getString("nama"));
                m.setTempatLahir(rs.getString("tempat_lahir"));
                m.setTglLahir(rs.getDate("tgl_lahir") == null ? null : rs.getDate("tgl_lahir").toLocalDate());
                m.setNik(rs.getString("nik"));
                m.setNoKk(rs.getString("no_kk"));
                m.setNoHp(rs.getString("no_hp"));
                m.setEmail(rs.getString("email"));
                m.setNoRekening(rs.getString("no_rekening"));
                m.setBank(rs.getString("bank"));
                m.setProdiId(rs.getInt("prodi_id"));
                m.setKodeDosenWali(rs.getString("kode_dosen_wali"));
                m.setNamaProdi(rs.getString("nama_prodi"));
                m.setNamaDosenWali(rs.getString("nama_dosen_wali"));
                list.add(m);
            }
        }
        return list;
    }

    private void setNullableString(PreparedStatement ps, int idx, String v) throws SQLException {
        if (v == null || v.trim().isEmpty()) ps.setNull(idx, Types.VARCHAR);
        else ps.setString(idx, v);
    }

    public int insert(Mahasiswa m) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, tempat_lahir, tgl_lahir, nik, no_kk, no_hp, email, "
                + "no_rekening, bank, prodi_id, kode_dosen_wali) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            setNullableString(ps, 3, m.getTempatLahir());
            if (m.getTglLahir() == null) ps.setNull(4, Types.DATE);
            else ps.setDate(4, Date.valueOf(m.getTglLahir()));
            setNullableString(ps, 5, m.getNik());
            setNullableString(ps, 6, m.getNoKk());
            setNullableString(ps, 7, m.getNoHp());
            setNullableString(ps, 8, m.getEmail());
            setNullableString(ps, 9, m.getNoRekening());
            setNullableString(ps, 10, m.getBank());
            ps.setInt(11, m.getProdiId());
            setNullableString(ps, 12, m.getKodeDosenWali());
            return ps.executeUpdate();
        }
    }

    public int update(Mahasiswa m) throws SQLException {
        String sql = "UPDATE mahasiswa SET nama = ?, tempat_lahir = ?, tgl_lahir = ?, nik = ?, no_kk = ?, "
                + "no_hp = ?, email = ?, no_rekening = ?, bank = ?, prodi_id = ?, kode_dosen_wali = ? WHERE nim = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            setNullableString(ps, 2, m.getTempatLahir());
            if (m.getTglLahir() == null) ps.setNull(3, Types.DATE);
            else ps.setDate(3, Date.valueOf(m.getTglLahir()));
            setNullableString(ps, 4, m.getNik());
            setNullableString(ps, 5, m.getNoKk());
            setNullableString(ps, 6, m.getNoHp());
            setNullableString(ps, 7, m.getEmail());
            setNullableString(ps, 8, m.getNoRekening());
            setNullableString(ps, 9, m.getBank());
            ps.setInt(10, m.getProdiId());
            setNullableString(ps, 11, m.getKodeDosenWali());
            ps.setString(12, m.getNim());
            return ps.executeUpdate();
        }
    }

    public int delete(String nim) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nim);
            return ps.executeUpdate();
        }
    }

    public List<ComboItem> findProdiOptions() throws SQLException {
        String sql = "SELECT prodi_id, nama_prodi FROM prodi ORDER BY nama_prodi";
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ComboItem(String.valueOf(rs.getInt("prodi_id")), rs.getString("nama_prodi")));
            }
        }
        return list;
    }

    public List<ComboItem> findDosenWaliOptions() throws SQLException {
        String sql = "SELECT kode_dosen, nama FROM dosen WHERE tipe = 'dosen' ORDER BY kode_dosen";
        List<ComboItem> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ComboItem(rs.getString("kode_dosen"),
                        rs.getString("kode_dosen") + " - " + rs.getString("nama")));
            }
        }
        return list;
    }
}
