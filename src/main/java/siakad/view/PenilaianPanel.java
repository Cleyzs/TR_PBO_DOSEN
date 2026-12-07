package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PenilaianPanel extends JPanel {

    public PenilaianPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Penilaian belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
