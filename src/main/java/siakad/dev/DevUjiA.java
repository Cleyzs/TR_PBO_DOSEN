package siakad.dev;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import siakad.dao.FakultasDAO;
import siakad.dao.PeriodeDAO;
import siakad.dao.PortalDAO;
import siakad.dao.ProdiDAO;
import siakad.dao.RuangDAO;
import siakad.dao.UserDAO;
import siakad.db.DatabaseConnection;
import siakad.model.Fakultas;
import siakad.model.Periode;
import siakad.model.Prodi;
import siakad.model.Ruang;
import siakad.model.User;
import siakad.util.PasswordUtil;
import siakad.util.Session;
import siakad.viewmodel.FakultasViewModel;
import siakad.viewmodel.LoginViewModel;
import siakad.viewmodel.PeriodeViewModel;
import siakad.viewmodel.ProdiViewModel;
import siakad.viewmodel.RuangViewModel;
import siakad.viewmodel.UserViewModel;

/**
 * Uji otomatis modul Anggota A (A2-A8) terhadap database yang sedang berjalan.
 *
 * Class ini bukan fitur aplikasi; hanya alat bantu pengujian di terminal.
 * Jalankan: mvn exec:java -Dexec.mainClass=siakad.dev.DevUjiA
 */
public class DevUjiA {

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== UJI MODUL ANGGOTA A ===");

        ujiPassword();
        ujiLogin();
        ujiFakultas();
        ujiProdi();
        ujiPeriode();
        ujiRuang();
        ujiUser();
        ujiPortal();

        System.out.println();
        System.out.println("HASIL: " + lulus + " lulus, " + gagal + " gagal");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- A2

    private static void ujiPassword() throws SQLException {
        System.out.println();
        System.out.println("-- A2: PasswordUtil --");

        User admin = new UserDAO().findByUsername("admin");
        cek("verify admin123 terhadap hash database", PasswordUtil.verify("admin123", admin.getPasswordHash()));
        cek("password salah ditolak", !PasswordUtil.verify("salah", admin.getPasswordHash()));

        String h1 = PasswordUtil.hash("x");
        String h2 = PasswordUtil.hash("x");
        cek("dua hash dari password sama berbeda (salt acak)", !h1.equals(h2));
        cek("keduanya tetap lolos verify", PasswordUtil.verify("x", h1) && PasswordUtil.verify("x", h2));
        cek("format hash pbkdf2$65536$...", h1.startsWith("pbkdf2$65536$") && h1.split("\\$").length == 4);
        cek("format rusak mengembalikan false", !PasswordUtil.verify("x", "bukan-hash"));
    }

    private static void ujiLogin() {
        System.out.println();
        System.out.println("-- A2: LoginViewModel --");

        LoginViewModel vm = new LoginViewModel();

        cek("login admin", vm.login("admin", "admin123") && Session.isAdmin());
        cek("login dosen + kode dosen terisi",
                vm.login("dosen1", "dosen123") && "D001".equals(Session.getKodeDosen()));
        cek("login mahasiswa + nim terisi",
                vm.login("mhs672099001", "mhs123") && "672099001".equals(Session.getNim()));

        cek("password salah -> pesan sama",
                !vm.login("admin", "salah") && "Username atau password salah.".equals(vm.getMessage()));
        cek("username tidak ada -> pesan sama",
                !vm.login("tidakada", "apa") && "Username atau password salah.".equals(vm.getMessage()));
        cek("field kosong ditolak",
                !vm.login("", "") && "Username dan password wajib diisi.".equals(vm.getMessage()));

        Session.logout();
    }

    // ---------------------------------------------------------------- A3

    private static void ujiFakultas() throws SQLException {
        System.out.println();
        System.out.println("-- A3: Fakultas --");

        FakultasDAO dao = new FakultasDAO();
        FakultasViewModel vm = new FakultasViewModel();
        bersihkanFakultasUji(dao);

        int awal = dao.findAll().size();

        cek("tambah fakultas", vm.save("Fakultas Uji A"));
        cek("jumlah bertambah satu", dao.findAll().size() == awal + 1);

        Fakultas baru = cariFakultas(dao, "Fakultas Uji A");
        cek("ubah nama fakultas", baru != null
                && vm.update(String.valueOf(baru.getFakultasId()), "Fakultas Uji B"));
        cek("hapus fakultas", vm.delete(String.valueOf(baru.getFakultasId())));
        cek("jumlah kembali seperti awal", dao.findAll().size() == awal);

        cek("nama kosong ditolak",
                !vm.save("") && "Nama fakultas wajib diisi.".equals(vm.getMessage()));
        cek("nama > 100 karakter ditolak",
                !vm.save("x".repeat(101)) && "Nama fakultas maksimal 100 karakter.".equals(vm.getMessage()));
        cek("hapus fakultas yang punya prodi ditolak ramah",
                !vm.delete("1") && vm.getMessage().startsWith("Operasi ditolak database"));
        cek("ID bukan angka ditolak",
                !vm.delete("abc") && "ID fakultas harus berupa angka.".equals(vm.getMessage()));
    }

    // ---------------------------------------------------------------- A4

    private static void ujiProdi() throws SQLException {
        System.out.println();
        System.out.println("-- A4: Program Studi --");

        ProdiDAO dao = new ProdiDAO();
        ProdiViewModel vm = new ProdiViewModel();
        bersihkanProdiUji(dao);

        cek("tambah prodi", vm.save("Prodi Uji A", "1"));

        Prodi baru = cariProdi(dao, "Prodi Uji A");
        cek("nama fakultas ikut terbaca dari JOIN",
                baru != null && "Fakultas Teknologi Informasi".equals(baru.getNamaFakultas()));
        cek("ubah prodi", baru != null
                && vm.update(String.valueOf(baru.getProdiId()), "Prodi Uji B", "1"));
        cek("hapus prodi", baru != null && vm.delete(String.valueOf(baru.getProdiId())));

        cek("nama prodi kosong ditolak",
                !vm.save("", "1") && "Nama program studi wajib diisi.".equals(vm.getMessage()));
        cek("fakultas belum dipilih ditolak",
                !vm.save("Prodi X", "") && "Fakultas wajib dipilih.".equals(vm.getMessage()));
        cek("hapus prodi yang dipakai mahasiswa ditolak ramah",
                !vm.delete("1") && vm.getMessage().startsWith("Operasi ditolak database"));
        cek("combo fakultas terisi", !vm.getFakultasOptions().isEmpty());
    }

    // ---------------------------------------------------------------- A5

    private static void ujiPeriode() throws SQLException {
        System.out.println();
        System.out.println("-- A5: Periode --");

        PeriodeDAO dao = new PeriodeDAO();
        PeriodeViewModel vm = new PeriodeViewModel();
        bersihkanPeriodeUji(dao);

        cek("tahun 2026-2028 ditolak",
                !vm.save("2026-2028", "1", "", "")
                && "Tahun ajaran harus berformat 2026-2027.".equals(vm.getMessage()));
        cek("semester 4 ditolak",
                !vm.save("2026-2027", "4", "", "")
                && "Semester harus 1, 2, atau 3.".equals(vm.getMessage()));
        cek("format tanggal salah ditolak",
                !vm.save("2027-2028", "1", "2027-01-01", "")
                && "Masa registrasi harus berformat yyyy-MM-dd HH:mm.".equals(vm.getMessage()));
        cek("akhir registrasi sebelum awal ditolak",
                !vm.save("2027-2028", "1", "2027-08-02 10:00", "2027-08-01 10:00")
                && "Akhir registrasi harus setelah awal registrasi.".equals(vm.getMessage()));

        cek("tambah periode baru (nonaktif)", vm.save("2028-2029", "1", "", ""));
        Periode baru = cariPeriode(dao, "2028-2029", 1);
        cek("periode baru selalu tidak aktif", baru != null && !baru.isAktif());
        if (baru != null) {
            cek("hapus periode uji", vm.delete(String.valueOf(baru.getPeriodeId())));
        }

        cek("jadikan periode 2 aktif", vm.jadikanAktif("2"));
        cek("tepat satu periode aktif dan itu periode 2", hitungAktif(dao) == 1
                && dao.findAktif() != null && dao.findAktif().getPeriodeId() == 2);

        boolean pesanBenar = false;
        try {
            dao.setAktif(999999);
        } catch (SQLException e) {
            pesanBenar = "Periode tidak ditemukan.".equals(e.getMessage());
        }
        cek("rollback: ID tidak ada -> error dan tidak ada yang kehilangan status aktif",
                pesanBenar && hitungAktif(dao) == 1
                && dao.findAktif() != null && dao.findAktif().getPeriodeId() == 2);

        vm.jadikanAktif("3");
        cek("kembali ke periode 3 (data contoh)", hitungAktif(dao) == 1
                && dao.findAktif() != null && dao.findAktif().getPeriodeId() == 3);
    }

    // ---------------------------------------------------------------- A6

    private static void ujiRuang() throws SQLException {
        System.out.println();
        System.out.println("-- A6: Ruang --");

        RuangDAO dao = new RuangDAO();
        RuangViewModel vm = new RuangViewModel();

        if (cariRuang(dao, "FTI999") != null) {
            vm.delete("FTI999");
        }

        cek("tambah ruang huruf kecil", vm.save("fti999", "30"));
        Ruang r = cariRuang(dao, "FTI999");
        cek("kode disimpan sebagai huruf besar", r != null && "FTI999".equals(r.getKodeRuang()));
        cek("kapasitas tersimpan 30", r != null && r.getKapasitas() == 30);

        cek("ubah kapasitas jadi 35", vm.update("FTI999", "35"));
        Ruang r2 = cariRuang(dao, "FTI999");
        cek("kapasitas terupdate", r2 != null && r2.getKapasitas() == 35);

        cek("kode duplikat ditolak ramah",
                !vm.save("FTI999", "10") && vm.getMessage().startsWith("Operasi ditolak database"));
        cek("hapus ruang uji", vm.delete("FTI999"));

        cek("kapasitas 0 ditolak",
                !vm.save("FTI000", "0") && "Kapasitas harus lebih dari 0.".equals(vm.getMessage()));
        cek("kode kosong ditolak",
                !vm.save("", "10") && "Kode ruang wajib diisi (maksimal 10 karakter).".equals(vm.getMessage()));
        cek("hapus ruang yang dipakai kelas ditolak ramah",
                !vm.delete("FTI455") && vm.getMessage().startsWith("Operasi ditolak database"));
    }

    // ---------------------------------------------------------------- A7

    private static void ujiUser() throws SQLException {
        System.out.println();
        System.out.println("-- A7: Pengelolaan Akun --");

        UserDAO dao = new UserDAO();
        UserViewModel vm = new UserViewModel();

        User lama = dao.findByUsername("mhsuji01");
        if (lama != null) {
            dao.delete(lama.getUserId());
        }

        cek("role mahasiswa tanpa nim ditolak",
                !vm.save("mhsuji01", "rahasia1", "mahasiswa", "", "")
                && "NIM wajib dipilih untuk role mahasiswa.".equals(vm.getMessage()));
        cek("role dosen tanpa kode ditolak",
                !vm.save("dsnuji01", "rahasia1", "dosen", "", "")
                && "Dosen wajib dipilih untuk role dosen.".equals(vm.getMessage()));
        cek("password < 6 ditolak",
                !vm.save("mhsuji01", "123", "mahasiswa", "672099001", "")
                && "Password minimal 6 karakter.".equals(vm.getMessage()));
        cek("username < 3 ditolak",
                !vm.save("ab", "rahasia1", "admin", "", "")
                && "Username harus 3 sampai 50 karakter.".equals(vm.getMessage()));
        cek("role tidak valid ditolak",
                !vm.save("mhsuji01", "rahasia1", "guru", "", "")
                && "Role tidak valid.".equals(vm.getMessage()));

        cek("tambah akun mahasiswa", vm.save("mhsuji01", "rahasia1", "mahasiswa", "672099002", ""));
        User baru = dao.findByUsername("mhsuji01");
        cek("password tersimpan sebagai hash pbkdf2",
                baru != null && baru.getPasswordHash().startsWith("pbkdf2$65536$"));
        cek("akun baru bisa login", new LoginViewModel().login("mhsuji01", "rahasia1"));

        cek("hapus akun yang sedang login ditolak",
                baru != null && !vm.delete(String.valueOf(baru.getUserId()))
                && "Akun yang sedang dipakai tidak dapat dihapus.".equals(vm.getMessage()));

        cek("reset password", baru != null
                && vm.resetPassword(String.valueOf(baru.getUserId()), "rahasia2"));
        cek("login dengan password baru", new LoginViewModel().login("mhsuji01", "rahasia2"));

        Session.logout();
        cek("hapus akun uji", baru != null && vm.delete(String.valueOf(baru.getUserId())));
        cek("akun uji benar-benar hilang", dao.findByUsername("mhsuji01") == null);

        cek("combo nim mahasiswa terisi", !vm.getMahasiswaOptions().isEmpty());
        cek("combo dosen terisi", !vm.getDosenOptions().isEmpty());
    }

    // ---------------------------------------------------------------- A8

    private static void ujiPortal() throws SQLException {
        System.out.println();
        System.out.println("-- A8: Portal Mahasiswa --");

        PortalDAO dao = new PortalDAO();

        Session.login(3, "mhs672099001", "mahasiswa", "672099001", null);

        List<String[]> kst = dao.findKst("672099001");
        cek("KST Siti berisi 5 baris", kst.size() == 5);
        cek("kolom KST lengkap (11 kolom)", !kst.isEmpty() && kst.get(0).length == 11);

        List<String[]> tugas = dao.findTugas("672099001");
        cek("tugas Siti berisi 3 baris", tugas.size() == 3);
        cek("tugas 1 status Sudah", "Sudah".equals(cariStatusTugas(tugas, "1")));
        cek("tugas 2 status Belum", "Belum".equals(cariStatusTugas(tugas, "2")));

        int baris = dao.kumpulkanTugas("672099001", 2, "Jawaban uji otomatis");
        cek("kumpulkan tugas 2 berhasil", baris >= 1);
        cek("status tugas 2 jadi Sudah",
                "Sudah".equals(cariStatusTugas(dao.findTugas("672099001"), "2")));

        int ubah = dao.kumpulkanTugas("672099001", 2, "Jawaban uji revisi");
        cek("kumpul ulang memperbarui jawaban", ubah >= 1);

        boolean ditolak = false;
        try {
            dao.kumpulkanTugas("672099002", 3, "Bukan peserta");
        } catch (IllegalStateException e) {
            ditolak = "Anda bukan peserta kelas ini.".equals(e.getMessage());
        }
        cek("bukan peserta kelas ditolak", ditolak);

        // batas_kumpul tugas 3 sementara dimundurkan ke masa lalu
        ubahBatasTugas(3, "2020-01-01 00:00:00");
        boolean lewat = false;
        try {
            dao.kumpulkanTugas("672099001", 3, "Terlambat");
        } catch (IllegalStateException e) {
            lewat = "Batas pengumpulan sudah lewat.".equals(e.getMessage());
        }
        cek("tugas yang batasnya sudah lewat ditolak", lewat);
        ubahBatasTugas(3, "2026-12-11 23:59:00");

        Session.logout();

        // bersihkan data uji
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM pengumpulan_tugas WHERE tugas_id = 2")) {
            ps.executeUpdate();
        }
        cek("data uji pengumpulan dibersihkan",
                "Belum".equals(cariStatusTugas(dao.findTugas("672099001"), "2")));
    }

    // ------------------------------------------------------------ bantuan

    private static void ubahBatasTugas(int tugasId, String batas) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE tugas SET batas_kumpul = ? WHERE tugas_id = ?")) {
            ps.setString(1, batas);
            ps.setInt(2, tugasId);
            ps.executeUpdate();
        }
    }

    private static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("[LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + nama);
        }
    }

    private static void bersihkanFakultasUji(FakultasDAO dao) throws SQLException {
        for (Fakultas f : dao.findAll()) {
            if (f.getNama().startsWith("Fakultas Uji")) {
                try {
                    dao.delete(f.getFakultasId());
                } catch (SQLException e) {
                    // masih dipakai, biarkan
                }
            }
        }
    }

    private static void bersihkanProdiUji(ProdiDAO dao) throws SQLException {
        for (Prodi p : dao.findAll()) {
            if (p.getNamaProdi().startsWith("Prodi Uji")) {
                try {
                    dao.delete(p.getProdiId());
                } catch (SQLException e) {
                    // masih dipakai, biarkan
                }
            }
        }
    }

    private static void bersihkanPeriodeUji(PeriodeDAO dao) throws SQLException {
        for (Periode p : dao.findAll()) {
            if ("2028-2029".equals(p.getTahunAjaran())) {
                try {
                    dao.delete(p.getPeriodeId());
                } catch (SQLException e) {
                    // masih dipakai, biarkan
                }
            }
        }
    }

    private static Fakultas cariFakultas(FakultasDAO dao, String nama) throws SQLException {
        for (Fakultas f : dao.findAll()) {
            if (nama.equals(f.getNama())) {
                return f;
            }
        }
        return null;
    }

    private static Prodi cariProdi(ProdiDAO dao, String nama) throws SQLException {
        for (Prodi p : dao.findAll()) {
            if (nama.equals(p.getNamaProdi())) {
                return p;
            }
        }
        return null;
    }

    private static Periode cariPeriode(PeriodeDAO dao, String tahun, int semester) throws SQLException {
        for (Periode p : dao.findAll()) {
            if (tahun.equals(p.getTahunAjaran()) && p.getSemester() == semester) {
                return p;
            }
        }
        return null;
    }

    private static Ruang cariRuang(RuangDAO dao, String kode) throws SQLException {
        for (Ruang r : dao.findAll()) {
            if (kode.equals(r.getKodeRuang())) {
                return r;
            }
        }
        return null;
    }

    private static long hitungAktif(PeriodeDAO dao) throws SQLException {
        return dao.findAll().stream().filter(Periode::isAktif).count();
    }

    private static String cariStatusTugas(List<String[]> daftar, String tugasId) {
        for (String[] baris : daftar) {
            if (tugasId.equals(baris[0])) {
                return baris[5];
            }
        }
        return null;
    }
}
