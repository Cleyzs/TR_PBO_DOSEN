package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Stub untuk modul Program Studi.
 *
 * Isi class ini diganti oleh pemilik modul. Nama file dan nama class
 * TIDAK boleh diubah supaya MainFrame tetap bisa memanggilnya.
 */
public class ProdiPanel extends JPanel {

    public ProdiPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Program Studi belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}