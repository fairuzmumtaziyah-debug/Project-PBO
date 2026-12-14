package View;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

// warna, font, helper
public final class Theme {
    public static final Color NAVY = new Color(0x1E3A5F);
    public static final Color NAVY_HOVER = new Color(0x2B4C7A);
    public static final Color AMBER = new Color(0xF59E0B);
    public static final Color AMBER_DARK = new Color(0xD98B06);
    public static final Color BG = new Color(0xF4F6FA);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color SIDEBAR_TEXT = new Color(0xCBD5E1);
    public static final Color ERROR = new Color(0xB91C1C);
    public static final Color BLUE = new Color(0x3B82F6);
    public static final Color GREEN = new Color(0x22C55E);

    private Theme() {}

    public static void install() {
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ToggleButton.selectedBackground", NAVY);
        UIManager.put("ToggleButton.selectedForeground", Color.WHITE);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.selectionBackground", new Color(0xDBEAFE));
        UIManager.put("Table.selectionForeground", TEXT);
    }

    // ---------- ikon ----------
    public static Icon icon(String name, int size, Color color) {
        FlatSVGIcon icon = new FlatSVGIcon("icons/" + name + ".svg", size, size);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color));
        return icon;
    }

    // ---------- teks ----------
    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        return label(text, Font.PLAIN, 13f, MUTED);
    }

    public static JLabel errorLabel() {
        JLabel l = label(" ", Font.PLAIN, 13f, ERROR);
        l.setIcon(null);
        return l;
    }

    public static void showError(JLabel l, String msg) {
        l.setIcon(icon("warn", 15, ERROR));
        l.setText(msg);
    }

    public static void clearError(JLabel l) {
        l.setIcon(null);
        l.setText(" ");
    }

    // ---------- tombol ----------
    public static JButton primaryButton(String text, String iconName) {
        JButton b = new JButton(text);
        b.setBackground(AMBER);
        b.setForeground(NAVY);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        b.setMargin(new Insets(8, 18, 8, 18));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (iconName != null) {
            b.setIcon(icon(iconName, 16, NAVY));
        }
        return b;
    }

    public static JButton secondaryButton(String text, String iconName, Color iconColor) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(iconColor == null ? TEXT : iconColor);
        b.setMargin(new Insets(8, 18, 8, 18));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (iconName != null) {
            b.setIcon(icon(iconName, 16, iconColor == null ? TEXT : iconColor));
        }
        return b;
    }

    // ---------- panel ----------
    public static JPanel card() {
        JPanel p = new RoundedPanel();
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }

    public static Border pagePadding() {
        return BorderFactory.createEmptyBorder(24, 28, 24, 28);
    }

    /** Panel putih dengan sudut membulat dan garis tepi tipis. */
    public static class RoundedPanel extends JPanel {
        public RoundedPanel() {
            setOpaque(false);
            setBackground(CARD);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JPanel statCard(String title, JLabel value, Color accent) {
        JPanel p = new RoundedPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(0, 8, 5, getHeight() - 16, 5, 5);
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 18));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 30f));
        value.setForeground(NAVY);
        JLabel t = label(title, Font.PLAIN, 13f, MUTED);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(value);
        return p;
    }

    // ---------- tabel ----------
    public static JTable table(String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(model);
        t.setRowHeight(34);
        t.setFillsViewportHeight(true);
        t.setShowGrid(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xEEF2F7));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setBackground(new Color(0xEEF2F7));
        h.setForeground(new Color(0x475569));
        h.setFont(h.getFont().deriveFont(Font.BOLD, 13f));
        h.setPreferredSize(new Dimension(0, 36));
        if (h.getDefaultRenderer() instanceof DefaultTableCellRenderer r) {
            r.setHorizontalAlignment(SwingConstants.LEFT);
        }
        return t;
    }

    public static DefaultTableModel model(JTable t) {
        return (DefaultTableModel) t.getModel();
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static void statusColumn(JTable t, int col) {
        t.getColumnModel().getColumn(col).setCellRenderer(new StatusRenderer());
    }

    public static Color[] statusColors(String status) {
        // {latar, teks}
        return switch (status) {
            case "Menunggu" -> new Color[]{new Color(0xFEF3C7), new Color(0x92400E)};
            case "Disetujui" -> new Color[]{new Color(0xDCFCE7), new Color(0x166534)};
            case "Ditolak", "Sudah Diklaim" -> new Color[]{new Color(0xFEE2E2), new Color(0x991B1B)};
            default -> new Color[]{new Color(0xDBEAFE), new Color(0x1E40AF)};
        };
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            String s = String.valueOf(value);
            Color[] c = statusColors(s);
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            wrap.setBackground(sel ? table.getSelectionBackground() : table.getBackground());
            JLabel pill = new JLabel(s) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setBackground(c[0]);
            pill.setForeground(c[1]);
            pill.setFont(pill.getFont().deriveFont(Font.BOLD, 12f));
            pill.setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
            wrap.add(pill);
            wrap.setBorder(BorderFactory.createEmptyBorder(table.getRowHeight() / 2 - 14, 0, 0, 0));
            return wrap;
        }
    }
}

