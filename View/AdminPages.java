package View;

import Controller.AppController;
import Model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// aku atmint
public final class AdminPages {
    private AdminPages() {}

    // Ringkasan
    public static class Ringkasan extends JPanel implements Refreshable {
        private final AppController app;
        private final JLabel total = new JLabel("0");
        private final JLabel menunggu = new JLabel("0");
        private final JLabel disetujui = new JLabel("0");
        private final JLabel info = Theme.label(" ", Font.PLAIN, 14f, Theme.TEXT);

        public Ringkasan(AppController app) {
            this.app = app;
            setLayout(new BorderLayout(0, 18));
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());

            JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
            stats.setOpaque(false);
            stats.add(Theme.statCard("Total Laporan", total, Theme.BLUE));
            stats.add(Theme.statCard("Klaim Menunggu", menunggu, Theme.AMBER));
            stats.add(Theme.statCard("Klaim Disetujui", disetujui, Theme.GREEN));
            add(stats, BorderLayout.NORTH);

            JPanel box = Theme.card();
            box.setLayout(new BorderLayout());
            box.add(info, BorderLayout.CENTER);
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.add(box, BorderLayout.NORTH);
            add(wrap, BorderLayout.CENTER);
        }

        @Override
        public void refresh() {
            ItemCatalog c = app.getCatalog();
            int tunggu = app.klaimMenunggu().size();
            int setuju = 0;
            for (Claim k : c.getClaims()) {
                if (k.getClaimStatus().equals("Disetujui")) {
                    setuju++;
                }
            }
            total.setText(String.valueOf(c.getLostReports().size() + c.getFoundReports().size()));
            menunggu.setText(String.valueOf(tunggu));
            disetujui.setText(String.valueOf(setuju));
            info.setText(tunggu == 0
                    ? "Tidak ada klaim yang menunggu verifikasi."
                    : "<html>Ada <b>" + tunggu + " klaim</b> menunggu verifikasi. Buka menu <b>Verifikasi Klaim</b>.</html>");
        }
    }

    // Semua Laporan
    public static class SemuaLaporan extends JPanel implements Refreshable {
        private final AppController app;
        private final JTable hilang = Theme.table("ID", "Barang", "Kategori", "Lokasi", "Deskripsi", "Tanggal", "Status");
        private final JTable temuan = Theme.table("ID", "Barang", "Kategori", "Lokasi", "Disimpan di", "Deskripsi", "Tanggal", "Status");

        public SemuaLaporan(AppController app) {
            this.app = app;
            setLayout(new GridLayout(2, 1, 0, 16));
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());
            Theme.statusColumn(hilang, 6);
            Theme.statusColumn(temuan, 7);
            hilang.getColumnModel().getColumn(0).setMaxWidth(60);
            hilang.getColumnModel().getColumn(4).setPreferredWidth(220);
            temuan.getColumnModel().getColumn(0).setMaxWidth(60);
            temuan.getColumnModel().getColumn(5).setPreferredWidth(220);
            add(section("Barang Hilang", hilang));
            add(section("Barang Ditemukan (Detail Lengkap Admin)", temuan));
        }

        private JPanel section(String title, JTable t) {
            JPanel p = new JPanel(new BorderLayout(0, 8));
            p.setOpaque(false);
            p.add(Theme.label(title, Font.BOLD, 15f, Theme.NAVY), BorderLayout.NORTH);
            p.add(Theme.scroll(t), BorderLayout.CENTER);
            return p;
        }

        @Override
        public void refresh() {
            Theme.model(hilang).setRowCount(0);
            for (LostReport r : app.getCatalog().getLostReports()) {
                Theme.model(hilang).addRow(new Object[]{r.getReportId(), r.getNamaItem(),
                        r.getKategori().getKategoriNama(), r.getLocation(), r.getDescription(),
                        r.getDate(), r.getStatus()});
            }
            Theme.model(temuan).setRowCount(0);
            for (FoundReport f : app.getCatalog().getFoundReports()) {
                Theme.model(temuan).addRow(new Object[]{f.getReportId(), f.getNamaItem(),
                        f.getKategori().getKategoriNama(), f.getLocation(), f.getStorageLocation(),
                        f.getDescription(), f.getDate(), f.getStatus()});
            }
        }
    }

    // Verifikasi
    public static class Verifikasi extends JPanel implements Refreshable {
        private final AppController app;
        private final JTable table = Theme.table("ID Klaim", "Pengklaim", "Barang", "Bukti Klaim", "Tanggal", "Status");
        private final List<Claim> tampil = new ArrayList<>();
        private final JTextArea detailAsli = new JTextArea(4, 20);
        private final JTextArea detailBukti = new JTextArea(4, 20);
        private final JButton setuju = Theme.primaryButton("Setujui", "check");
        private final JButton tolak = Theme.secondaryButton("Tolak", "x", Theme.ERROR);
        private final Runnable onChange;

        public Verifikasi(AppController app, Runnable onChange) {
            this.app = app;
            this.onChange = onChange;
            setLayout(new BorderLayout(0, 12));
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());

            Theme.statusColumn(table, 5);
            table.getColumnModel().getColumn(0).setMaxWidth(85);
            add(Theme.scroll(table), BorderLayout.CENTER);

            JPanel compare = new JPanel(new GridLayout(1, 2, 14, 0));
            compare.setOpaque(false);
            compare.add(compareCard("Detail Asli Barang Temuan", detailAsli));
            compare.add(compareCard("Bukti Kepemilikan dari Pengklaim", detailBukti));

            JPanel act = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            act.setOpaque(false);
            act.add(tolak);
            act.add(setuju);

            JPanel bottom = new JPanel(new BorderLayout(0, 10));
            bottom.setOpaque(false);
            bottom.add(compare, BorderLayout.CENTER);
            bottom.add(act, BorderLayout.SOUTH);
            add(bottom, BorderLayout.SOUTH);

            setuju.setEnabled(false);
            tolak.setEnabled(false);
            tampilkanPerbandingan(null);
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    int r = table.getSelectedRow();
                    boolean ada = r >= 0 && r < tampil.size();
                    setuju.setEnabled(ada);
                    tolak.setEnabled(ada);
                    tampilkanPerbandingan(ada ? tampil.get(r) : null);
                }
            });
            setuju.addActionListener(e -> proses(true));
            tolak.addActionListener(e -> proses(false));
        }

        private JPanel compareCard(String title, JTextArea area) {
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setOpaque(false);
            JPanel c = Theme.card();
            c.setLayout(new BorderLayout(0, 6));
            c.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            c.add(Theme.label(title, Font.BOLD, 14f, Theme.NAVY), BorderLayout.NORTH);
            c.add(area, BorderLayout.CENTER);
            return c;
        }

        private void tampilkanPerbandingan(Claim c) {
            if (c == null) {
                detailAsli.setText("Pilih klaim pada tabel untuk melihat deskripsi asli, lokasi ditemukan, dan tempat penyimpanan.");
                detailBukti.setText("Pilih klaim pada tabel untuk membandingkan bukti/ciri-ciri dari pengklaim.");
                return;
            }
            FoundReport f = c.getFoundReport();
            detailAsli.setText("Barang: " + f.getNamaItem() + " (" + f.getKategori().getKategoriNama() + ")\n"
                    + "Lokasi ditemukan: " + f.getLocation() + " | Disimpan di: " + f.getStorageLocation() + "\n"
                    + "Deskripsi asli: " + f.getDescription());
            detailBukti.setText("Pengklaim: " + c.getUser().getName() + " (" + c.getUser().getEmail() + ")\n"
                    + "Tanggal klaim: " + c.getClaimDate() + "\n"
                    + "Bukti / ciri-ciri: " + c.getBuktiKepemilikan());
        }

        private void proses(boolean ya) {
            int r = table.getSelectedRow();
            if (r < 0 || r >= tampil.size()) {
                return;
            }
            Claim c = tampil.get(r);
            int ok = JOptionPane.showConfirmDialog(this,
                    (ya ? "Setujui" : "Tolak") + " klaim #" + c.getClaimId() + " oleh "
                            + c.getUser().getName() + " untuk " + c.getFoundReport().getNamaItem() + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                app.verifikasiKlaim(c, ya);
            } catch (KlaimTidakValidException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            refresh();
            onChange.run();
        }

        @Override
        public void refresh() {
            tampil.clear();
            tampil.addAll(app.klaimMenunggu());
            Theme.model(table).setRowCount(0);
            for (Claim c : tampil) {
                Theme.model(table).addRow(new Object[]{c.getClaimId(), c.getUser().getName(),
                        c.getFoundReport().getNamaItem(), c.getBuktiKepemilikan(),
                        c.getClaimDate(), c.getClaimStatus()});
            }
            tampilkanPerbandingan(null);
        }
    }
}
