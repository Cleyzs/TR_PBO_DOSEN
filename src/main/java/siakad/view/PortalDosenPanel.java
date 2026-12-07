package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PortalDosenPanel extends JPanel {

    public PortalDosenPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Portal Dosen belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
