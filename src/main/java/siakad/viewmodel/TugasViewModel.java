package siakad.viewmodel;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.TugasDAO;
import siakad.model.Tugas;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;

public class TugasViewModel extends BaseViewModel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final TugasDAO dao = new TugasDAO();

    private List<ComboItem> kelasOptions = new ArrayList<>();
    private List<Tugas> items = new ArrayList<>();
    private List<String[]> peserta = new ArrayList<>();
    private List<String[]> pengumpulan = new ArrayList<>();
    private List<String[]> belumKumpul = new ArrayList<>();
    private int kelasId = -1;
    private int selectedTugasId = -1;

    public void loadKelasOptions() {
        try {
            kelasOptions = dao.findKelasOptions(Session.getRole(), Session.getKodeDosen());
            firePropertyChange("kelasOptions", null, kelasOptions);
            if (!kelasOptions.isEmpty()) {
                loadByKelas(kelasOptions.get(0).getId());
            }
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public void loadByKelas(String kelasIdText) {
        if (kelasIdText == null || kelasIdText.isBlank()) {
            kelasId = -1;
            items = new ArrayList<>();
            peserta = new ArrayList<>();
            firePropertyChange("items", null, items);
            firePropertyChange("peserta", null, peserta);
            return;
        }
        try {
            kelasId = Integer.parseInt(kelasIdText.trim());
            items = dao.findByKelas(kelasId);
            peserta = dao.findPeserta(kelasId);

            // Reset daftar pengumpulan SEBELUM memancarkan event "items".
            // Urutan ini penting: panel memilih tugas pertama saat event "items"
            // tiba, dan pengumpulan tugas itu langsung dimuat. Kalau reset
            // dilakukan setelahnya, hasil pemuatan tersebut ikut terhapus.
            selectedTugasId = -1;
            pengumpulan = new ArrayList<>();
            belumKumpul = new ArrayList<>();

            firePropertyChange("pengumpulan", null, pengumpulan);
            firePropertyChange("items", null, items);
            firePropertyChange("peserta", null, peserta);
        } catch (NumberFormatException e) {
            setMessage("ID kelas tidak valid.", true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public boolean save(String judul, String deskripsi, String batasKumpulText) {
        if (kelasId <= 0) {
            setMessage("Pilih kelas terlebih dahulu.", true);
            return false;
        }
        if (!cekHakDosen()) {
            return false;
        }
        if (judul == null || judul.isBlank() || judul.trim().length() > 150) {
            setMessage("Judul tugas wajib diisi (maksimal 150 karakter).", true);
            return false;
        }
        LocalDateTime batas = parseBatasKumpul(batasKumpulText);
        if (batas == null) {
            return false;
        }
        if (!batas.isAfter(LocalDateTime.now())) {
            setMessage("Batas kumpul harus setelah waktu sekarang.", true);
            return false;
        }

        try {
            Tugas t = new Tugas();
            t.setKelasId(kelasId);
            t.setJudul(judul.trim());
            t.setDeskripsi(deskripsi != null ? deskripsi.trim() : "");
            t.setBatasKumpul(batas);
            dao.insert(t);
            setMessage("Tugas berhasil ditambahkan.", false);
            loadByKelas(String.valueOf(kelasId));
            return true;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public boolean update(String tugasIdText, String judul, String deskripsi, String batasKumpulText) {
        if (tugasIdText == null || tugasIdText.isBlank()) {
            setMessage("Pilih tugas yang akan diubah terlebih dahulu.", true);
            return false;
        }
        if (!cekHakDosen()) {
            return false;
        }
        if (judul == null || judul.isBlank() || judul.trim().length() > 150) {
            setMessage("Judul tugas wajib diisi (maksimal 150 karakter).", true);
            return false;
        }
        LocalDateTime batas = parseBatasKumpul(batasKumpulText);
        if (batas == null) {
            return false;
        }

        try {
            Tugas t = new Tugas();
            t.setTugasId(Integer.parseInt(tugasIdText.trim()));
            t.setJudul(judul.trim());
            t.setDeskripsi(deskripsi != null ? deskripsi.trim() : "");
            t.setBatasKumpul(batas);
            dao.update(t);
            setMessage("Tugas berhasil diperbarui.", false);
            loadByKelas(String.valueOf(kelasId));
            return true;
        } catch (NumberFormatException e) {
            setMessage("ID tugas tidak valid.", true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public boolean delete(String tugasIdText) {
        if (tugasIdText == null || tugasIdText.isBlank()) {
            setMessage("Pilih tugas yang akan dihapus terlebih dahulu.", true);
            return false;
        }
        if (!cekHakDosen()) {
            return false;
        }
        try {
            int tugasId = Integer.parseInt(tugasIdText.trim());
            dao.delete(tugasId);
            setMessage("Tugas berhasil dihapus.", false);
            loadByKelas(String.valueOf(kelasId));
            return true;
        } catch (NumberFormatException e) {
            setMessage("ID tugas tidak valid.", true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Tugas sudah memiliki pengumpulan, tidak dapat dihapus."), true);
            return false;
        }
    }

    public void loadPengumpulan(String tugasIdText) {
        if (tugasIdText == null || tugasIdText.isBlank()) {
            selectedTugasId = -1;
            pengumpulan = new ArrayList<>();
            belumKumpul = new ArrayList<>();
            firePropertyChange("pengumpulan", null, pengumpulan);
            return;
        }
        try {
            selectedTugasId = Integer.parseInt(tugasIdText.trim());
            pengumpulan = dao.findPengumpulan(selectedTugasId);
            belumKumpul = dao.findBelumMengumpulkan(selectedTugasId);
            firePropertyChange("pengumpulan", null, pengumpulan);
        } catch (NumberFormatException e) {
            setMessage("ID tugas tidak valid.", true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public boolean beriNilai(String pengumpulanIdText, String nilaiText) {
        if (pengumpulanIdText == null || pengumpulanIdText.isBlank()) {
            setMessage("Pilih data pengumpulan mahasiswa terlebih dahulu.", true);
            return false;
        }
        if (!cekHakDosen()) {
            return false;
        }
        Double nilai = null;
        if (nilaiText != null && !nilaiText.isBlank()) {
            try {
                nilai = Double.parseDouble(nilaiText.trim().replace(",", "."));
            } catch (NumberFormatException e) {
                setMessage("Nilai tugas harus berupa angka.", true);
                return false;
            }
            if (nilai < 0 || nilai > 100) {
                setMessage("Nilai tugas harus antara 0 sampai 100.", true);
                return false;
            }
        }

        try {
            int pengumpulanId = Integer.parseInt(pengumpulanIdText.trim());
            dao.updateNilaiTugas(pengumpulanId, nilai);
            setMessage("Nilai tugas berhasil disimpan.", false);
            if (selectedTugasId > 0) {
                loadPengumpulan(String.valueOf(selectedTugasId));
            }
            return true;
        } catch (NumberFormatException e) {
            setMessage("ID pengumpulan tidak valid.", true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    private LocalDateTime parseBatasKumpul(String text) {
        if (text == null || text.isBlank()) {
            setMessage("Batas kumpul harus berformat yyyy-MM-dd HH:mm.", true);
            return null;
        }
        try {
            return LocalDateTime.parse(text.trim(), FMT);
        } catch (DateTimeParseException e) {
            setMessage("Batas kumpul harus berformat yyyy-MM-dd HH:mm.", true);
            return null;
        }
    }

    private boolean cekHakDosen() {
        if (Session.isDosen()) {
            try {
                String pemilik = dao.findKodeDosenKelas(kelasId);
                if (pemilik == null || !pemilik.equals(Session.getKodeDosen())) {
                    setMessage("Anda hanya dapat mengelola tugas pada kelas yang Anda ampu.", true);
                    return false;
                }
            } catch (SQLException e) {
                setMessage(DialogUtil.translateSql(e, ""), true);
                return false;
            }
        }
        return true;
    }

    public List<ComboItem> getKelasOptions() {
        return kelasOptions;
    }

    public List<Tugas> getItems() {
        return items;
    }

    public List<String[]> getPeserta() {
        return peserta;
    }

    public List<String[]> getPengumpulan() {
        return pengumpulan;
    }

    public List<String[]> getBelumKumpul() {
        return belumKumpul;
    }
}