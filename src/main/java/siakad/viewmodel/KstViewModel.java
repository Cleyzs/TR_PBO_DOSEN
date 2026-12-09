package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.KstDAO;
import siakad.dao.KstException;
import siakad.model.KelasTersedia;
import siakad.model.KstRow;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;

public class KstViewModel extends BaseViewModel {
    private final KstDAO dao = new KstDAO();

    private String nim;
    private int periodeAktifId = -1;
    private String periodeLabel = "-";
    private List<KelasTersedia> kelasTersedia = new ArrayList<>();
    private List<KstRow> kstSaya = new ArrayList<>();
    private List<ComboItem> mahasiswaOptions = new ArrayList<>();
    private int totalSks = 0;

    public void init() {
        try {
            periodeAktifId = dao.findPeriodeAktifId();
            periodeLabel = dao.findPeriodeAktifLabel();
            firePropertyChange("periode", null, periodeLabel);

            if (periodeAktifId == -1) {
                setMessage("Belum ada periode kuliah yang aktif.", true);
                return;
            }

            if (Session.isMahasiswa()) {
                this.nim = Session.getNim();
            } else {
                mahasiswaOptions = dao.findMahasiswaOptions();
                firePropertyChange("mahasiswaOptions", null, mahasiswaOptions);
                if (!mahasiswaOptions.isEmpty()) {
                    this.nim = mahasiswaOptions.get(0).getId();
                }
            }

            loadKelas();
            loadKst();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public void setNim(String nim) {
        if (Session.isMahasiswa()) {
            return;
        }
        this.nim = nim;
        loadKst();
    }

    public void loadKelas() {
        if (periodeAktifId == -1) {
            return;
        }
        try {
            kelasTersedia = dao.findKelasTersedia(periodeAktifId);
            firePropertyChange("kelas", null, kelasTersedia);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public void loadKst() {
        if (periodeAktifId == -1 || nim == null || nim.isBlank()) {
            kstSaya = new ArrayList<>();
            totalSks = 0;
            firePropertyChange("kst", null, kstSaya);
            firePropertyChange("totalSks", null, totalSks);
            return;
        }
        try {
            kstSaya = dao.findByNim(nim, periodeAktifId);
            totalSks = dao.hitungTotalSks(nim, periodeAktifId);
            firePropertyChange("kst", null, kstSaya);
            firePropertyChange("totalSks", null, totalSks);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public boolean tambah(String kelasIdText) {
        if (nim == null || nim.isBlank()) {
            setMessage("Pilih mahasiswa terlebih dahulu.", true);
            return false;
        }
        if (kelasIdText == null || kelasIdText.isBlank()) {
            setMessage("Pilih kelas terlebih dahulu.", true);
            return false;
        }
        try {
            int kelasId = Integer.parseInt(kelasIdText.trim());
            dao.tambahKst(nim, kelasId);
            setMessage("KST berhasil ditambahkan.", false);
            loadKelas();
            loadKst();
            return true;
        } catch (NumberFormatException e) {
            setMessage("ID kelas tidak valid.", true);
            return false;
        } catch (KstException e) {
            setMessage(e.getMessage(), true);
            loadKelas();
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public boolean batalkan(String krsIdText) {
        if (nim == null || nim.isBlank()) {
            setMessage("Pilih mahasiswa terlebih dahulu.", true);
            return false;
        }
        if (krsIdText == null || krsIdText.isBlank()) {
            setMessage("Pilih baris KST terlebih dahulu.", true);
            return false;
        }
        try {
            int krsId = Integer.parseInt(krsIdText.trim());
            dao.batalkanKst(krsId, nim);
            setMessage("KST berhasil dibatalkan.", false);
            loadKelas();
            loadKst();
            return true;
        } catch (NumberFormatException e) {
            setMessage("ID KST tidak valid.", true);
            return false;
        } catch (KstException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Hapus pengumpulan tugas terkait terlebih dahulu."), true);
            return false;
        }
    }

    public List<KelasTersedia> getKelasTersedia() {
        return kelasTersedia;
    }

    public List<KstRow> getKstSaya() {
        return kstSaya;
    }

    public List<ComboItem> getMahasiswaOptions() {
        return mahasiswaOptions;
    }

    public int getTotalSks() {
        return totalSks;
    }

    public String getPeriodeLabel() {
        return periodeLabel;
    }
}