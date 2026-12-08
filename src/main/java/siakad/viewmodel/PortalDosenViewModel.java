package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.PortalDosenDAO;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.Session;

public class PortalDosenViewModel extends BaseViewModel {

    private final PortalDosenDAO dao = new PortalDosenDAO();
    private List<String[]> kelas = new ArrayList<>();
    private List<String[]> peserta = new ArrayList<>();

    public List<String[]> getKelas() { return kelas; }
    public List<String[]> getPeserta() { return peserta; }

    /** Kode dosen diambil dari Session, bukan dari input. */
    public void load() {
        try {
            kelas = dao.findKelasDiampu(Session.getKodeDosen());
            firePropertyChange("items", null, kelas);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public void loadPeserta(String kelasId) {
        try {
            peserta = dao.findPeserta(Integer.parseInt(kelasId.trim()));
            firePropertyChange("peserta", null, peserta);
        } catch (NumberFormatException e) {
            setMessage("Pilih kelas terlebih dahulu.", true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }
}
