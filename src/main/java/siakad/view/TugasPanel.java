package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class TugasPanel extends JPanel {

    public TugasPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Tugas belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
