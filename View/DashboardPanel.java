package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

// Dashboard
public class DashboardPanel extends JPanel {
    public static class Item {
        final String title;
        final String icon;
        final JPanel page;

        public Item(String title, String icon, JPanel page) {
            this.title = title;
            this.icon = icon;
            this.page = page;
        }
    }

    private final JLabel pageTitle = Theme.label("", Font.BOLD, 20f, Theme.NAVY);
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<NavButton> buttons = new ArrayList<>();
    private final List<Item> items;
    private final IntSupplier badge;
    private final String badgeTitle;

    public DashboardPanel(String subtitle, List<Item> items, Runnable onLogout, IntSupplier badge, String badgeTitle) {
        this.items = items;
        this.badge = badge;
        this.badgeTitle = badgeTitle;
        setLayout(new BorderLayout());

        JPanel side = new JPanel();
        side.setBackground(Theme.NAVY);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        side.setPreferredSize(new Dimension(230, 0));

        JLabel logo = Theme.label("Lost & Found", Font.BOLD, 18f, Color.WHITE);
        logo.setIcon(Theme.icon("search", 22, Theme.AMBER));
        logo.setIconTextGap(10);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = Theme.label(subtitle, Font.PLAIN, 12f, new Color(0x94A3B8));
        sub.setBorder(BorderFactory.createEmptyBorder(0, 32, 0, 0));
        sub.setAlignmentX(LEFT_ALIGNMENT);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setBorder(BorderFactory.createEmptyBorder(6, 8, 18, 8));
        head.setAlignmentX(LEFT_ALIGNMENT);
        head.add(logo);
        head.add(Box.createVerticalStrut(2));
        head.add(sub);
        side.add(head);

        for (Item it : items) {
            content.add(it.page, it.title);
            NavButton b = new NavButton(it.title, it.icon);
            b.addActionListener(e -> show(it.title));
            buttons.add(b);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());
        NavButton out = new NavButton("Keluar", "out");
        out.addActionListener(e -> onLogout.run());
        side.add(out);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 28, 16, 28)));
        top.add(pageTitle, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        right.add(top, BorderLayout.NORTH);
        content.setBackground(Theme.BG);
        right.add(content, BorderLayout.CENTER);

        add(side, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        show(items.get(0).title);
    }

    public void show(String title) {
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            boolean on = it.title.equals(title);
            buttons.get(i).setSelectedItem(on);
            if (on) {
                if (it.page instanceof Refreshable r) {
                    r.refresh();
                }
                pageTitle.setText(it.title);
                cards.show(content, it.title);
            }
        }
        updateBadge();
    }

    private void updateBadge() {
        if (badge == null) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).title.equals(badgeTitle)) {
                buttons.get(i).setBadge(badge.getAsInt());
            }
        }
    }

    private static class NavButton extends JButton {
        private final String iconName;
        private boolean selected;
        private boolean hover;
        private int badge;

        NavButton(String text, String iconName) {
            super(text);
            this.iconName = iconName;
            setHorizontalAlignment(LEFT);
            setIconTextGap(12);
            setFont(getFont().deriveFont(14f));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
            setSelectedItem(false);
        }

        void setSelectedItem(boolean on) {
            selected = on;
            Color c = on ? Theme.NAVY : Theme.SIDEBAR_TEXT;
            setForeground(c);
            setFont(getFont().deriveFont(on ? Font.BOLD : Font.PLAIN));
            setIcon(Theme.icon(iconName, 18, c));
            repaint();
        }

        void setBadge(int n) {
            badge = n;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.AMBER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (hover) {
                g2.setColor(Theme.NAVY_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
            if (badge > 0) {
                Graphics2D b = (Graphics2D) g.create();
                b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                String s = String.valueOf(badge);
                b.setFont(getFont().deriveFont(Font.BOLD, 11f));
                int w = Math.max(20, b.getFontMetrics().stringWidth(s) + 12);
                int x = getWidth() - w - 12;
                int y = (getHeight() - 20) / 2;
                b.setColor(new Color(0xEF4444));
                b.fillRoundRect(x, y, w, 20, 20, 20);
                b.setColor(Color.WHITE);
                b.drawString(s, x + (w - b.getFontMetrics().stringWidth(s)) / 2,
                        y + 14);
                b.dispose();
            }
        }
    }
}
