package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class KstPanel extends JPanel {

    public KstPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("KST belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
