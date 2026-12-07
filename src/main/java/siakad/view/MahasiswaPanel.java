package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MahasiswaPanel extends JPanel {

    public MahasiswaPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Mahasiswa belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
