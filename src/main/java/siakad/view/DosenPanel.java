package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DosenPanel extends JPanel {

    public DosenPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Dosen belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
