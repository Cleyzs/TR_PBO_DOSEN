package siakad.view;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MataKuliahPanel extends JPanel {

    public MataKuliahPanel() {
        setLayout(new BorderLayout());
        JLabel lblInfo = new JLabel("Mata Kuliah belum dibuat", SwingConstants.CENTER);
        add(lblInfo, BorderLayout.CENTER);
    }
}
