package siakad.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;

/**
 * Gaya tampilan seragam untuk panel SIAKAD.
 * Semua method aman dipanggil setelah initComponents() (tidak menyentuh kode generated).
 */
public final class UiTheme {

    public static final Color BG = new Color(0xF4F6F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(0x1F6FEB);
    public static final Color PRIMARY_DARK = new Color(0x1A5FD0);
    public static final Color DANGER = new Color(0xDC3545);
    public static final Color DANGER_DARK = new Color(0xBB2D3B);
    public static final Color NEUTRAL = new Color(0xE9EEF2);
    public static final Color NEUTRAL_DARK = new Color(0xD5DCE2);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color HEADER_BG = new Color(0x1E293B);
    public static final Color ZEBRA = new Color(0xF1F5F9);
    public static final Color BORDER = new Color(0xDDE3EA);
    public static final Color CHIP_OK_BG = new Color(0xE6F4EA);
    public static final Color CHIP_OK_FG = new Color(0x1A7F37);
    public static final Color CHIP_ERR_BG = new Color(0xFDE8E8);
    public static final Color CHIP_ERR_FG = new Color(0xB42318);

    private UiTheme() {
    }

    /** Latar panel utama (abu-abu terang lembut). */
    public static void background(JComponent c) {
        c.setBackground(BG);
    }

    /** Panel permukaan putih. */
    public static void surface(JComponent c) {
        c.setBackground(SURFACE);
    }

    /** Judul seksi menggantikan TitledBorder standar. */
    public static void sectionTitle(JComponent c, String title) {
        TitledBorder tb = new TitledBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                " " + title + " ",
                TitledBorder.LEADING,
                TitledBorder.DEFAULT_POSITION,
                new Font("Dialog", Font.BOLD, 12),
                MUTED);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(9, 0, 0, 0),
                BorderFactory.createCompoundBorder(
                        tb, BorderFactory.createEmptyBorder(2, 6, 6, 6))));
    }

    /** Garis tipis untuk kontrol input di dalam panel putih. */
    public static void inputBorder(JComponent c) {
        c.setBorder(BorderFactory.createLineBorder(NEUTRAL_DARK, 1));
    }

    /** Header tabel gelap + ukuran baris + padding sel. */
    public static void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setSelectionBackground(PRIMARY);
        t.setSelectionForeground(Color.WHITE);
        t.setFont(t.getFont().deriveFont(12f));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 32));
        if (!Boolean.TRUE.equals(t.getClientProperty("siakad.ui.keepRenderer"))) {
            t.setDefaultRenderer(Object.class, zebraRenderer());
        }
        t.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        hasFocus, row, column);
                setBackground(HEADER_BG);
                setForeground(Color.WHITE);
                setFont(getFont().deriveFont(Font.BOLD, 12f));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, HEADER_BG),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)));
                return c;
            }
        });
        pasangAutoWidth(t);
    }

    /**
     * Menyesuaikan lebar kolom setiap kali isi model berubah, supaya teks
     * tidak terpotong (mis. nama mata kuliah panjang).
     */
    private static void pasangAutoWidth(final JTable t) {
        if (Boolean.TRUE.equals(t.getClientProperty("siakad.ui.autoWidth"))) {
            return;
        }
        t.putClientProperty("siakad.ui.autoWidth", Boolean.TRUE);
        t.getModel().addTableModelListener(e -> autoWidth(t));
        t.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                autoWidth(t);
            }
        });
    }

    public static void autoWidth(JTable t) {
        if (t.getColumnCount() == 0) {
            return;
        }
        java.awt.FontMetrics headFm = t.getTableHeader().getFontMetrics(
                t.getTableHeader().getFont().deriveFont(Font.BOLD, 12f));
        java.awt.FontMetrics cellFm = t.getFontMetrics(t.getFont().deriveFont(12f));
        int[] lebar = new int[t.getColumnCount()];
        for (int c = 0; c < t.getColumnCount(); c++) {
            String judul = String.valueOf(t.getColumnName(c));
            lebar[c] = headFm.stringWidth(judul) + 30;
        }
        int baris = Math.min(t.getRowCount(), 60);
        for (int r = 0; r < baris; r++) {
            for (int c = 0; c < t.getColumnCount(); c++) {
                Object v = t.getValueAt(r, c);
                int w = cellFm.stringWidth(v == null ? "" : v.toString()) + 28;
                if (w > lebar[c]) {
                    lebar[c] = w;
                }
            }
        }
        int total = 0;
        for (int c = 0; c < t.getColumnCount(); c++) {
            int w = Math.max(64, lebar[c]);
            total += w;
            t.getColumnModel().getColumn(c).setPreferredWidth(w);
        }
        // Jika isi tabel lebih lebar dari area tampil, biarkan muncul scroll
        // horizontal daripada memotong teks dengan elipsis.
        int tersedia = t.getParent() == null ? 0 : t.getParent().getWidth();
        if (tersedia > 0 && total > tersedia) {
            t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        } else {
            t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        }
    }

    /**
     * Warna baris zebra untuk sel yang tidak terpilih; dipakai dari dalam
     * DefaultTableCellRenderer milik panel.
     */
    public static void zebra(Component c, int row, boolean selected) {
        if (selected) {
            c.setBackground(PRIMARY);
            c.setForeground(Color.WHITE);
        } else {
            c.setBackground(row % 2 == 0 ? SURFACE : ZEBRA);
            c.setForeground(TEXT);
        }
    }

    /** Tombol utama (biru) dan tombol berbahaya (merah). */
    public static void button(JButton b, Color bg, Color bgHover) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(bgHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
    }

    public static void primaryButton(JButton b) {
        button(b, PRIMARY, PRIMARY_DARK);
    }

    public static void dangerButton(JButton b) {
        button(b, DANGER, DANGER_DARK);
    }

    /** Tombol netral (abu-abu) untuk aksi sekunder. */
    public static void ghostButton(JButton b) {
        b.setBackground(NEUTRAL);
        b.setForeground(TEXT);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(NEUTRAL_DARK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(NEUTRAL);
            }
        });
    }

    public static void strong(JLabel l) {
        l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
        l.setForeground(TEXT);
    }

    public static void strong(JLabel l, Color color) {
        l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
        l.setForeground(color);
    }

    public static void muted(JLabel l) {
        l.setFont(l.getFont().deriveFont(12f));
        l.setForeground(MUTED);
    }

    public static void combo(javax.swing.JComboBox<?> c) {
        c.setBackground(SURFACE);
        c.setForeground(TEXT);
        c.setFont(c.getFont().deriveFont(12f));
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NEUTRAL_DARK, 1),
                BorderFactory.createEmptyBorder(1, 2, 1, 2)));
        if (!Boolean.TRUE.equals(c.getClientProperty("siakad.ui.comboRenderer"))) {
            c.putClientProperty("siakad.ui.comboRenderer", Boolean.TRUE);
            c.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    Component comp = super.getListCellRendererComponent(list, value, index,
                            isSelected, cellHasFocus);
                    comp.setFont(comp.getFont().deriveFont(12f));
                    if (index < 0) {
                        comp.setBackground(SURFACE);
                        comp.setForeground(TEXT);
                    } else if (isSelected) {
                        comp.setBackground(PRIMARY);
                        comp.setForeground(Color.WHITE);
                    } else {
                        comp.setBackground(SURFACE);
                        comp.setForeground(TEXT);
                    }
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                    return comp;
                }
            });
        }
    }

    /**
     * Menyetel default UI global agar komponen bawaan (tab, tabel, input,
     * scrollbar) ikut bernuansa sama. Panggil sekali sebelum membuat komponen.
     */
    public static void installDefaults() {
        if (Boolean.TRUE.equals(javax.swing.UIManager.get("siakad.ui.installed"))) {
            return;
        }
        javax.swing.UIManager.put("siakad.ui.installed", Boolean.TRUE);
        javax.swing.UIManager.put("Panel.background", BG);
        javax.swing.UIManager.put("OptionPane.background", SURFACE);
        javax.swing.UIManager.put("OptionPane.messageForeground", TEXT);
        javax.swing.UIManager.put("Label.foreground", TEXT);
        javax.swing.UIManager.put("Label.font", new Font("Dialog", Font.PLAIN, 12));
        javax.swing.UIManager.put("Button.font", new Font("Dialog", Font.BOLD, 12));
        javax.swing.UIManager.put("TextField.font", new Font("Dialog", Font.PLAIN, 12));
        javax.swing.UIManager.put("TextArea.font", new Font("Dialog", Font.PLAIN, 12));
        javax.swing.UIManager.put("ComboBox.font", new Font("Dialog", Font.PLAIN, 12));
        javax.swing.UIManager.put("Table.font", new Font("Dialog", Font.PLAIN, 12));
        javax.swing.UIManager.put("TableHeader.font", new Font("Dialog", Font.BOLD, 12));
        javax.swing.UIManager.put("Table.selectionBackground", PRIMARY);
        javax.swing.UIManager.put("Table.selectionForeground", Color.WHITE);
        javax.swing.UIManager.put("Table.gridColor", BORDER);
        javax.swing.UIManager.put("Table.showGrid", Boolean.FALSE);
        javax.swing.UIManager.put("ScrollPane.background", SURFACE);
        javax.swing.UIManager.put("Viewport.background", SURFACE);
        javax.swing.UIManager.put("TabbedPane.font", new Font("Dialog", Font.BOLD, 12));
        javax.swing.UIManager.put("TabbedPane.background", BG);
        javax.swing.UIManager.put("TabbedPane.selected", SURFACE);
        javax.swing.UIManager.put("TabbedPane.foreground", TEXT);
        javax.swing.UIManager.put("TabbedPane.selectedForeground", PRIMARY);
        javax.swing.UIManager.put("TabbedPane.contentBorderInsets", new java.awt.Insets(1, 0, 0, 0));
        javax.swing.UIManager.put("TabbedPane.focus", BG);
        javax.swing.UIManager.put("ComboBox.disabledBackground", new java.awt.Color(0xF1F3F5));
        javax.swing.UIManager.put("ComboBox.disabledForeground", MUTED);
        javax.swing.UIManager.put("TextField.disabledBackground", new java.awt.Color(0xF1F3F5));
        javax.swing.UIManager.put("TextField.inactiveForeground", MUTED);
        javax.swing.UIManager.put("Label.disabledForeground", MUTED);
        javax.swing.UIManager.put("Button.disabledText", MUTED);
    }

    /** Garis tepi halus untuk area tabel (menggantikan border bevel bawaan). */
    public static void tableScrollBorder(JScrollPane sp) {
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
    }

    public static void field(JTextComponent tf) {
        tf.setFont(tf.getFont().deriveFont(12f));
        tf.setBackground(SURFACE);
        tf.setForeground(TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NEUTRAL_DARK, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        tf.setCaretColor(TEXT);
    }

    /** Latar putih + garis tipis untuk JScrollPane berisi JTextArea. */
    public static void styleTextAreaScroll(JScrollPane scroll) {
        scroll.setBackground(SURFACE);
        scroll.getViewport().setBackground(SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(NEUTRAL_DARK, 1));
    }

    /** Label status gaya "chip" (latar lembut, teks berwarna). */
    public static void statusChip(JLabel lbl, String teksAwal) {
        lbl.setOpaque(true);
        lbl.setFont(lbl.getFont().deriveFont(12f));
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        status(lbl, teksAwal, false);
    }

    public static void status(JLabel lbl, String teks, boolean error) {
        lbl.setText(teks);
        lbl.setBackground(error ? CHIP_ERR_BG : CHIP_OK_BG);
        lbl.setForeground(error ? CHIP_ERR_FG : CHIP_OK_FG);
    }

    /** Renderer sel bergaris zebra + padding, dipakai tabel yang tidak punya renderer sendiri. */
    public static javax.swing.table.TableCellRenderer zebraRenderer() {
        return new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected,
                        hasFocus, row, column);
                zebra(c, row, isSelected);
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return c;
            }
        };
    }

    /** Terapkan renderer zebra ke beberapa tabel sekaligus. */
    public static void zebraTables(JTable... tables) {
        for (JTable t : tables) {
            t.setDefaultRenderer(Object.class, zebraRenderer());
        }
    }

    public static void tabbedPane(javax.swing.JTabbedPane tabs) {
        tabs.setBackground(BG);
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 12f));
    }

    /** Tombol menu samping (latar gelap, teks terang, rata kiri). */
    public static void sidebarButton(JButton b) {
        b.setBackground(HEADER_BG);
        b.setForeground(new Color(0xE2E8F0));
        b.setFont(b.getFont().deriveFont(Font.PLAIN, 13f));
        b.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(0x334155));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(HEADER_BG);
            }
        });
    }

    // ================= Tema otomatis untuk seluruh view =================

    private static final String MARK = "siakad.ui.themed";

    /**
     * Menyeragamkan tampilan satu view (panel atau frame) beserta seluruh
     * komponen di dalamnya. Aman dipanggil berulang kali.
     */
    public static void applyTheme(Component root) {
        if (root == null) {
            return;
        }
        if (root instanceof javax.swing.JFrame) {
            java.awt.Container cp = ((javax.swing.JFrame) root).getContentPane();
            cp.setBackground(BG);
            if (cp instanceof JComponent) {
                ((JComponent) cp).putClientProperty(MARK, Boolean.TRUE);
            }
        } else if (root instanceof JComponent) {
            root.setBackground(BG);
        }
        walk(root, true);
        if (root instanceof Component) {
            root.revalidate();
            root.repaint();
        }
    }

    private static void walk(Component c, boolean isRoot) {
        String judulBorder = (c instanceof JComponent) ? titledTitle(((JComponent) c).getBorder()) : null;

        if (c instanceof JTable) {
            styleTable((JTable) c);
        } else if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            sp.setBackground(SURFACE);
            if (sp.getViewport() != null) {
                sp.getViewport().setBackground(SURFACE);
            }
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.getHorizontalScrollBar().setUnitIncrement(16);
            if (judulBorder != null) {
                sectionTitle(sp, judulBorder);
            } else if (sp.getViewport() != null && sp.getViewport().getView() instanceof JTable) {
                tableScrollBorder(sp);
            }
        } else if (c instanceof javax.swing.JTabbedPane) {
            tabbedPane((javax.swing.JTabbedPane) c);
        } else if (c instanceof JButton) {
            themeButton((JButton) c);
        } else if (c instanceof javax.swing.JComboBox) {
            combo((javax.swing.JComboBox<?>) c);
            comboWarna((javax.swing.JComboBox<?>) c);
        } else if (c instanceof javax.swing.JCheckBox || c instanceof javax.swing.JRadioButton) {
            c.setBackground(SURFACE);
            c.setForeground(TEXT);
            c.setFont(c.getFont().deriveFont(12f));
        } else if (c instanceof JTextComponent) {
            field((JTextComponent) c);
        } else if (c instanceof JLabel) {
            beriRuangLabel((JLabel) c);
        } else if (c instanceof javax.swing.JPanel) {
            c.setBackground(isRoot ? BG : SURFACE);
        }

        if (c instanceof JComponent && !(c instanceof JScrollPane) && judulBorder != null) {
            sectionTitle((JComponent) c, judulBorder);
        }

        if (c instanceof java.awt.Container && !(c instanceof JTable)
                && !(c instanceof javax.swing.JComboBox)) {
            for (Component child : ((java.awt.Container) c).getComponents()) {
                walk(child, false);
            }
        }
    }

    private static void themeButton(JButton b) {
        if (Boolean.TRUE.equals(b.getClientProperty(MARK))) {
            return;
        }
        b.putClientProperty(MARK, Boolean.TRUE);
        String teks = b.getText() == null ? "" : b.getText().toLowerCase();
        if (teks.contains("logout") || teks.contains("keluar") || teks.contains("hapus")
                || teks.contains("batalkan")) {
            dangerButton(b);
        } else if (teks.contains("login") || teks.contains("masuk") || teks.contains("simpan")
                || teks.contains("tambah") || teks.contains("ambil") || teks.contains("ubah")
                || teks.contains("kumpulkan") || teks.contains("proses") || teks.contains("cari")
                || teks.contains("nilai") || teks.contains("reset")) {
            primaryButton(b);
        } else {
            ghostButton(b);
        }
    }

    /**
     * Memberi sedikit ruang kanan pada label agar huruf terakhir tidak
     * terpotong akibat pembulatan lebar teks oleh font.
     */
    private static void beriRuangLabel(JLabel l) {
        if (Boolean.TRUE.equals(l.getClientProperty(MARK))) {
            return;
        }
        l.putClientProperty(MARK, Boolean.TRUE);
        javax.swing.border.Border b = l.getBorder();
        if (b == null) {
            l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        } else {
            l.setBorder(BorderFactory.createCompoundBorder(b,
                    BorderFactory.createEmptyBorder(0, 0, 0, 6)));
        }
        // Label panjang dalam layout GroupLayout bisa terpotong; beri teks
        // lengkap sebagai tooltip supaya tetap terbaca pengguna.
        if (l.getToolTipText() == null && l.getText() != null
                && l.getText().trim().length() > 12) {
            l.setToolTipText(l.getText().trim());
        }
    }

    /** Combo yang dinonaktifkan tetap terbaca (bukan abu-abu pudar). */
    private static void comboWarna(javax.swing.JComboBox<?> c) {
        c.setBackground(c.isEnabled() ? SURFACE : new java.awt.Color(0xF1F3F5));
        c.setForeground(c.isEnabled() ? TEXT : MUTED);
        if (!Boolean.TRUE.equals(c.getClientProperty("siakad.ui.comboDisabled"))) {
            c.putClientProperty("siakad.ui.comboDisabled", Boolean.TRUE);
            final javax.swing.ListCellRenderer<?> lama = c.getRenderer();
            c.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    Component comp = super.getListCellRendererComponent(list, value, index,
                            isSelected, cellHasFocus);
                    comp.setFont(comp.getFont().deriveFont(12f));
                    if (index < 0) {
                        boolean aktif = list == null || list.isEnabled();
                        comp.setBackground(aktif ? SURFACE : new java.awt.Color(0xF1F3F5));
                        comp.setForeground(aktif ? TEXT : MUTED);
                    } else if (isSelected) {
                        comp.setBackground(PRIMARY);
                        comp.setForeground(Color.WHITE);
                    } else {
                        comp.setBackground(SURFACE);
                        comp.setForeground(TEXT);
                    }
                    setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                    return comp;
                }
            });
        }
    }

    /**
     * Mengubah teks label panjang menjadi HTML yang membungkus pada lebar
     * tertentu, supaya kalimat petunjuk tidak terpotong.
     */
    public static void wrapLabel(JLabel l, int lebarPx) {
        String t = l.getText();
        if (t == null || t.trim().isEmpty() || t.startsWith("<html>")) {
            return;
        }
        l.setText("<html><body style='width:" + lebarPx + "px'>" + t + "</body></html>");
    }

    /** Mengambil judul dari TitledBorder, termasuk yang dibungkus CompoundBorder. */    private static String titledTitle(javax.swing.border.Border b) {
        if (b instanceof TitledBorder) {
            String t = ((TitledBorder) b).getTitle();
            return t == null ? null : t.trim();
        }
        if (b instanceof javax.swing.border.CompoundBorder) {
            javax.swing.border.CompoundBorder cb = (javax.swing.border.CompoundBorder) b;
            String t = titledTitle(cb.getOutsideBorder());
            return t != null ? t : titledTitle(cb.getInsideBorder());
        }
        return null;
    }
}
