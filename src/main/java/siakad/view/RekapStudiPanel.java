package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class RekapStudiPanel extends JPanel {

    public RekapStudiPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Rekap Studi belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
