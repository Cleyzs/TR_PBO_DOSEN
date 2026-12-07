package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class JadwalPanel extends JPanel {

    public JadwalPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Jadwal Kuliah belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
