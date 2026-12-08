package siakad.view;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import siakad.util.ComboItem;

final class PanelKit {

    private PanelKit() {}

    static void addRow(JPanel form, int row, String label, JComponent comp) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 6, 3, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = row;
        form.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(comp, g);
    }

    static DefaultTableModel readOnlyModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static void showStatus(JLabel lbl, String msg, boolean error) {
        lbl.setText(msg == null || msg.isEmpty() ? " " : msg);
        lbl.setForeground(error ? new Color(180, 0, 0) : new Color(0, 128, 0));
    }

    static JPanel buttonBar(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : buttons) p.add(b);
        return p;
    }

    static void fill(JComboBox<ComboItem> cmb, java.util.List<ComboItem> items) {
        cmb.removeAllItems();
        for (ComboItem it : items) cmb.addItem(it);
    }

    static void selectById(JComboBox<ComboItem> cmb, String id) {
        String target = id == null ? "" : id;
        for (int i = 0; i < cmb.getItemCount(); i++) {
            if (cmb.getItemAt(i).getId().equals(target)) { cmb.setSelectedIndex(i); return; }
        }
        if (cmb.getItemCount() > 0) cmb.setSelectedIndex(0);
    }

    static String selectedId(JComboBox<ComboItem> cmb) {
        Object o = cmb.getSelectedItem();
        return o instanceof ComboItem ? ((ComboItem) o).getId() : "";
    }

    static String nz(String s) { return s == null ? "" : s; }
}
