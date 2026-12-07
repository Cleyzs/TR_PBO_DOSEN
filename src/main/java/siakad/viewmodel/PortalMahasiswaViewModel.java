package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.PortalDAO;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.Session;
import siakad.util.Validator;

/**
 * Logika Portal Mahasiswa.
 *
 * NIM selalu diambil dari Session, tidak pernah dari input pengguna,
 * supaya mahasiswa tidak bisa melihat data mahasiswa lain.
 */
public class PortalMahasiswaViewModel extends BaseViewModel {

    private final PortalDAO dao = new PortalDAO();
    private List<String[]> kst = new ArrayList<>();
    private List<String[]> tugas = new ArrayList<>();

    public List<String[]> getKst() {
        return kst;
    }

    public List<String[]> getTugas() {
        return tugas;
    }

    public void loadKst() {
        String nim = Session.getNim();
        if (nim == null) {
            setMessage("Halaman ini hanya untuk mahasiswa.", true);
            return;
        }
        try {
            kst = dao.findKst(nim);
            firePropertyChange("kst", null, kst);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public void loadTugas() {
        String nim = Session.getNim();
        if (nim == null) {
            setMessage("Halaman ini hanya untuk mahasiswa.", true);
            return;
        }
        try {
            tugas = dao.findTugas(nim);
            firePropertyChange("tugas", null, tugas);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    /**
     * Mengumpulkan tugas. Mengumpulkan ulang tetap boleh selama belum
     * melewati batas_kumpul.
     */
    public boolean kumpulkan(String tugasIdText, String jawaban) {
        try {
            Validator.requireNotBlank("Jawaban", jawaban);
            int tugasId = Validator.parseInt("ID tugas", tugasIdText);

            dao.kumpulkanTugas(Session.getNim(), tugasId, jawaban);
            setMessage("Tugas berhasil dikumpulkan.", false);
            loadTugas();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (IllegalStateException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }
}
