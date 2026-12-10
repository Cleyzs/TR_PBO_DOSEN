package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.NilaiDAO;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;
import siakad.util.Session;

public class NilaiViewModel extends BaseViewModel {

    private final NilaiDAO dao = new NilaiDAO();
    private List<String[]> peserta = new ArrayList<>();
    private List<ComboItem> kelasOptions = new ArrayList<>();

    public List<String[]> getPeserta() { return peserta; }
    public List<ComboItem> getKelasOptions() { return kelasOptions; }

    public List<ComboItem> getSkalaOptions() {
        try {
            return dao.findSkalaNilaiOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    /** Opsi kelas sesuai role di Session (admin: periode aktif, dosen: kelas miliknya). */
    public void loadKelas() {
        try {
            kelasOptions = dao.findKelasOptions(Session.getRole(), Session.getKodeDosen());
            firePropertyChange("kelas", null, kelasOptions);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public void loadPeserta(String kelasId) {
        if (kelasId == null || kelasId.trim().isEmpty()) {
            peserta = new ArrayList<>();
            firePropertyChange("items", null, peserta);
            return;
        }
        try {
            peserta = dao.findPesertaByKelas(Integer.parseInt(kelasId.trim()));
            firePropertyChange("items", null, peserta);
        } catch (NumberFormatException e) {
            setMessage("Pilih kelas dan peserta terlebih dahulu.", true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public boolean simpanNilai(String krsId, String kelasId, String nilaiHuruf) {
        if (krsId == null || krsId.trim().isEmpty() || kelasId == null || kelasId.trim().isEmpty()) {
            setMessage("Pilih kelas dan peserta terlebih dahulu.", true);
            return false;
        }
        String nilai = nilaiHuruf == null ? "" : nilaiHuruf.trim().toUpperCase();
        if (!nilai.isEmpty() && !daftarNilaiValid().contains(nilai)) {
            setMessage("Nilai harus salah satu dari: " + String.join(", ", daftarNilaiValid())
                    + ", atau dikosongkan.", true);
            return false;
        }
        try {
            int krs = Integer.parseInt(krsId.trim());
            int kelas = Integer.parseInt(kelasId.trim());
            if (Session.isDosen()) {
                String pengampu = dao.findKodeDosenKelas(kelas);
                if (pengampu == null || !pengampu.equals(Session.getKodeDosen())) {
                    setMessage("Anda hanya dapat menilai kelas yang Anda ampu.", true);
                    return false;
                }
            }
            int n = dao.updateNilai(krs, kelas, nilai.isEmpty() ? null : nilai);
            if (n == 0) {
                setMessage("Peserta tidak ditemukan di kelas ini.", true);
                return false;
            }
            setMessage("Nilai berhasil disimpan.", false);
            loadPeserta(kelasId);
            return true;
        } catch (NumberFormatException e) {
            setMessage("Pilih kelas dan peserta terlebih dahulu.", true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
        return false;
    }

    /** Daftar nilai huruf yang sah menurut tabel skala_nilai. */
    private List<String> daftarNilaiValid() {
        List<String> daftar = new ArrayList<>();
        for (ComboItem item : getSkalaOptions()) {
            String id = item.getId();
            if (id != null && !id.trim().isEmpty()) {
                daftar.add(id.trim().toUpperCase());
            }
        }
        if (daftar.isEmpty()) {
            daftar.addAll(java.util.Arrays.asList("A", "AB", "B", "BC", "C", "D", "E"));
        }
        return daftar;
    }
}
