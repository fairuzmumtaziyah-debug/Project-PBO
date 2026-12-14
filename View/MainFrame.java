package View;

import Controller.AppController;
import Model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final AppController app;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private JPanel dashboard;

    public MainFrame(AppController app) {
        super("Lost & Found");
        this.app = app;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setSize(1120, 700);
        setLocationRelativeTo(null);

        root.add(new LoginPanel(app, this::showUser, this::showAdmin), "login");
        setContentPane(root);
        showLogin();
    }

    private void showLogin() {
        cards.show(root, "login");
        if (dashboard != null) {
            root.remove(dashboard);
            dashboard = null;
        }
    }

    private void tampil(JPanel d) {
        if (dashboard != null) {
            root.remove(dashboard);
        }
        dashboard = d;
        root.add(d, "dash");
        cards.show(root, "dash");
        root.revalidate();
        root.repaint();
    }

    private void showUser(User user) {
        List<DashboardPanel.Item> items = List.of(
                new DashboardPanel.Item("Beranda", "home", new UserPages.Beranda(app, user)),
                new DashboardPanel.Item("Lapor Hilang", "edit", new UserPages.Lapor(app, user, true)),
                new DashboardPanel.Item("Lapor Temuan", "box", new UserPages.Lapor(app, user, false)),
                new DashboardPanel.Item("Katalog", "book", new UserPages.Katalog(app, user)),
                new DashboardPanel.Item("Klaim Saya", "list", new UserPages.KlaimSaya(app, user)),
                new DashboardPanel.Item("Notifikasi", "bell", new UserPages.Notif(user)));
        tampil(new DashboardPanel("User: " + user.getName(), items, this::showLogin,
                () -> user.viewNotifikasi().size(), "Notifikasi"));
    }

    private void showAdmin() {
        DashboardPanel[] ref = new DashboardPanel[1];
        List<DashboardPanel.Item> items = List.of(
                new DashboardPanel.Item("Ringkasan", "chart", new AdminPages.Ringkasan(app)),
                new DashboardPanel.Item("Semua Laporan", "folder", new AdminPages.SemuaLaporan(app)),
                new DashboardPanel.Item("Verifikasi Klaim", "check", new AdminPages.Verifikasi(app, () -> {})));
        ref[0] = new DashboardPanel("Admin", items, this::showLogin, null, null);
        tampil(ref[0]);
    }
}
