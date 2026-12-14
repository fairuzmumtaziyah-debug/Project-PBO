package View;

import Controller.AppController;
import Model.User;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
    private boolean adminMode = false;

    public LoginPanel(AppController app, Consumer<User> onUser, Runnable onAdmin) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        // sisi kiri (branding)
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(Theme.NAVY);
        left.setPreferredSize(new Dimension(430, 0));
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel ic = new JLabel(Theme.icon("search", 84, Theme.AMBER));
        ic.setAlignmentX(CENTER_ALIGNMENT);
        JLabel t = Theme.label("Lost & Found", Font.BOLD, 30f, Color.WHITE);
        t.setAlignmentX(CENTER_ALIGNMENT);
        JLabel s = Theme.label("Sistem manajemen barang hilang dan temuan", Font.PLAIN, 14f, Theme.SIDEBAR_TEXT);
        s.setAlignmentX(CENTER_ALIGNMENT);
        brand.add(ic);
        brand.add(Box.createVerticalStrut(14));
        brand.add(t);
        brand.add(Box.createVerticalStrut(6));
        brand.add(s);
        left.add(brand);

        // sisi kanan (form)
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.BG);
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        card.setPreferredSize(new Dimension(400, 400));

        JLabel hello = Theme.label("Selamat datang", Font.BOLD, 22f, Theme.NAVY);
        JLabel hint = Theme.label("Masuk untuk melanjutkan", Font.PLAIN, 13f, Theme.MUTED);

        JToggleButton tabUser = new JToggleButton("User", true);
        JToggleButton tabAdmin = new JToggleButton("Admin");
        ButtonGroup bg = new ButtonGroup();
        bg.add(tabUser);
        bg.add(tabAdmin);
        for (JToggleButton b : new JToggleButton[]{tabUser, tabAdmin}) {
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.putClientProperty("JButton.buttonType", "roundRect");
        }
        JPanel tabs = new JPanel(new GridLayout(1, 2, 6, 0));
        tabs.setOpaque(false);
        tabs.add(tabUser);
        tabs.add(tabAdmin);

        JTextField nama = new JTextField();
        JTextField email = new JTextField();
        nama.putClientProperty("JTextField.placeholderText", "Nama lengkap");
        email.putClientProperty("JTextField.placeholderText", "nama@email.com");

        JPanel userForm = new JPanel();
        userForm.setOpaque(false);
        userForm.setLayout(new BoxLayout(userForm, BoxLayout.Y_AXIS));
        userForm.add(left(Theme.fieldLabel("Nama")));
        userForm.add(Box.createVerticalStrut(4));
        userForm.add(left(nama));
        userForm.add(Box.createVerticalStrut(10));
        userForm.add(left(Theme.fieldLabel("Email (untuk akun baru)")));
        userForm.add(Box.createVerticalStrut(4));
        userForm.add(left(email));

        JLabel adminInfo = Theme.label("<html>Masuk langsung sebagai Admin untuk memverifikasi klaim.</html>",
                Font.PLAIN, 13f, Theme.MUTED);
        JPanel adminForm = new JPanel(new BorderLayout());
        adminForm.setOpaque(false);
        adminForm.add(adminInfo, BorderLayout.NORTH);

        CardLayout forms = new CardLayout();
        JPanel formHolder = new JPanel(forms);
        formHolder.setOpaque(false);
        formHolder.add(userForm, "user");
        formHolder.add(adminForm, "admin");

        JLabel error = Theme.errorLabel();
        JButton go = Theme.primaryButton("Masuk", null);

        tabUser.addActionListener(e -> {
            adminMode = false;
            forms.show(formHolder, "user");
            Theme.clearError(error);
        });
        tabAdmin.addActionListener(e -> {
            adminMode = true;
            forms.show(formHolder, "admin");
            Theme.clearError(error);
        });

        Runnable submit = () -> {
            if (adminMode) {
                onAdmin.run();
                return;
            }
            String n = nama.getText().trim();
            if (n.isBlank()) {
                Theme.showError(error, "Nama tidak boleh kosong.");
                return;
            }
            User u = app.cariUser(n);
            if (u == null) {
                String em = email.getText().trim();
                if (em.isBlank()) {
                    Theme.showError(error, "Email wajib diisi untuk akun baru.");
                    return;
                }
                u = app.buatUser(n, em);
            }
            nama.setText("");
            email.setText("");
            Theme.clearError(error);
            onUser.accept(u);
        };
        go.addActionListener(e -> submit.run());
        nama.addActionListener(e -> submit.run());
        email.addActionListener(e -> submit.run());

        go.setAlignmentX(LEFT_ALIGNMENT);
        go.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        card.add(left(hello));
        card.add(Box.createVerticalStrut(2));
        card.add(left(hint));
        card.add(Box.createVerticalStrut(18));
        card.add(left(tabs));
        card.add(Box.createVerticalStrut(18));
        card.add(left(formHolder));
        card.add(Box.createVerticalStrut(8));
        card.add(left(error));
        card.add(Box.createVerticalGlue());
        card.add(go);

        right.add(card);
        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }
}

