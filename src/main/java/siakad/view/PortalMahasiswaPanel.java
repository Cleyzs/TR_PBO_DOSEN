package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Stub untuk modul Portal Mahasiswa.
 *
 * Isi class ini diganti oleh pemilik modul. Nama file dan nama class
 * TIDAK boleh diubah supaya MainFrame tetap bisa memanggilnya.
 */
public class PortalMahasiswaPanel extends JPanel {

    public PortalMahasiswaPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Portal Mahasiswa belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}