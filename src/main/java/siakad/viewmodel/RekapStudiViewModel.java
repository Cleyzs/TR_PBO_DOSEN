package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.KelasDAO;
import siakad.dao.NilaiDAO;
import siakad.util.BaseViewModel;
import siakad.util.ComboItem;
import siakad.util.DialogUtil;

public class RekapStudiViewModel extends BaseViewModel {

    private final NilaiDAO dao = new NilaiDAO();
    private final KelasDAO kelasDao = new KelasDAO();
    private List<String[]> nilai = new ArrayList<>();
    private double ips;
    private double ipk;

    public List<String[]> getNilai() { return nilai; }
    public double getIps() { return ips; }
    public double getIpk() { return ipk; }

    public List<ComboItem> getMahasiswaOptions() {
        try {
            return dao.findMahasiswaOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    public List<ComboItem> getPeriodeOptions() {
        try {
            return kelasDao.findPeriodeOptions();
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return new ArrayList<>();
        }
    }

    /** periodeId kosong = semua periode (IPS ikut semua periode = IPK). */
    public void hitung(String nim, String periodeId) {
        if (nim == null || nim.trim().isEmpty()) {
            setMessage("Pilih mahasiswa terlebih dahulu.", true);
            return;
        }
        try {
            int periode = (periodeId == null || periodeId.trim().isEmpty()) ? 0 : Integer.parseInt(periodeId.trim());
            nilai = dao.findNilaiByNim(nim.trim(), periode);
            ipk = dao.hitungIpk(nim.trim());
            ips = periode == 0 ? ipk : dao.hitungIps(nim.trim(), periode);
            firePropertyChange("rekap", null, nilai);
        } catch (NumberFormatException e) {
            setMessage("Periode tidak valid.", true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }
}
