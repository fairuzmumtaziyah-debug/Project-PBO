package View;

import Controller.AppController;
import Model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// kamu member
public final class UserPages {
    private UserPages() {}

    private static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(Theme.BG);
        p.setBorder(Theme.pagePadding());
        return p;
    }

    // Beranda
    public static class Beranda extends JPanel implements Refreshable {
        private final AppController app;
        private final User user;
        private final JLabel hilang = new JLabel("0");
        private final JLabel temuan = new JLabel("0");
        private final JLabel klaim = new JLabel("0");
        private final JTextArea aktivitas = new JTextArea();

        public Beranda(AppController app, User user) {
            this.app = app;
            this.user = user;
            setLayout(new BorderLayout(0, 18));
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());

            JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
            stats.setOpaque(false);
            stats.add(Theme.statCard("Barang Hilang", hilang, Theme.BLUE));
            stats.add(Theme.statCard("Barang Ditemukan", temuan, Theme.GREEN));
            stats.add(Theme.statCard("Klaim Saya", klaim, Theme.AMBER));
            add(stats, BorderLayout.NORTH);

            JPanel box = Theme.card();
            box.setLayout(new BorderLayout(0, 8));
            box.add(Theme.label("Aktivitas terbaru", Font.BOLD, 15f, Theme.NAVY), BorderLayout.NORTH);
            aktivitas.setEditable(false);
            aktivitas.setOpaque(false);
            aktivitas.setLineWrap(true);
            aktivitas.setWrapStyleWord(true);
            aktivitas.setFont(aktivitas.getFont().deriveFont(14f));
            box.add(aktivitas, BorderLayout.CENTER);
            add(box, BorderLayout.CENTER);
        }

        @Override
        public void refresh() {
            hilang.setText(String.valueOf(app.getCatalog().getLostReports().size()));
            temuan.setText(String.valueOf(app.getCatalog().getFoundReports().size()));
            klaim.setText(String.valueOf(app.klaimUser(user).size()));

            StringBuilder sb = new StringBuilder();
            List<Notifikasi> notif = user.viewNotifikasi();
            for (int i = notif.size() - 1; i >= 0 && i >= notif.size() - 5; i--) {
                sb.append("\u2022  ").append(notif.get(i).getPesan())
                        .append("   (").append(notif.get(i).getDate()).append(")\n");
            }
            List<ItemReport> rep = user.viewReports();
            for (int i = rep.size() - 1; i >= 0 && i >= rep.size() - 5; i--) {
                sb.append("\u2022  Laporan ").append(rep.get(i).getNamaItem())
                        .append(" dibuat   (").append(rep.get(i).getDate()).append(")\n");
            }
            if (sb.length() == 0) {
                sb.append("Belum ada aktivitas.");
            }
            aktivitas.setText(sb.toString());
        }
    }

    // Form Lapor
    public static class Lapor extends JPanel implements Refreshable {
        private final AppController app;
        private final User user;
        private final boolean hilang;
        private final JTextField nama = new JTextField();
        private final JComboBox<String> kategori = new JComboBox<>(AppController.NAMA_KATEGORI);
        private final JTextField lokasi = new JTextField();
        private final JTextField simpan = new JTextField();
        private final JTextArea deskripsi = new JTextArea(4, 20);
        private final JTextField tanggal = new JTextField();
        private final JLabel error = Theme.errorLabel();

        public Lapor(AppController app, User user, boolean hilang) {
            this.app = app;
            this.user = user;
            this.hilang = hilang;
            setLayout(new BorderLayout());
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());

            JPanel card = Theme.card();
            card.setLayout(new GridBagLayout());

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.insets = new Insets(0, 0, 4, 0);
            int row = 0;

            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 14, 0);
            card.add(Theme.label(hilang ? "Lapor Barang Hilang" : "Lapor Barang Temuan", Font.BOLD, 18f, Theme.NAVY), gc);
            gc.insets = new Insets(0, 0, 4, 0);

            row = tambah(card, gc, row, "Nama barang", nama);
            row = tambah(card, gc, row, "Kategori", kategori);
            row = tambah(card, gc, row, hilang ? "Lokasi terakhir terlihat" : "Lokasi ditemukan", lokasi);
            if (!hilang) {
                row = tambah(card, gc, row, "Barang disimpan di mana", simpan);
            }
            deskripsi.setLineWrap(true);
            deskripsi.setWrapStyleWord(true);
            JScrollPane dsp = new JScrollPane(deskripsi);
            dsp.setPreferredSize(new Dimension(100, 90));
            row = tambah(card, gc, row, "Deskripsi", dsp);
            tanggal.setEditable(false);
            row = tambah(card, gc, row, hilang ? "Tanggal hilang" : "Tanggal ditemukan", tanggal);

            gc.gridy = row++;
            card.add(error, gc);

            JButton batal = Theme.secondaryButton("Batal", null, null);
            JButton kirim = Theme.primaryButton("Kirim Laporan", "check");
            batal.addActionListener(e -> reset());
            kirim.addActionListener(e -> kirim());
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            btns.setOpaque(false);
            btns.add(batal);
            btns.add(kirim);
            gc.gridy = row;
            gc.insets = new Insets(6, 0, 0, 0);
            card.add(btns, gc);

            card.setPreferredSize(new Dimension(560, card.getPreferredSize().height));
            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            wrap.setOpaque(false);
            wrap.add(card);
            add(wrap, BorderLayout.NORTH);
        }

        private int tambah(JPanel card, GridBagConstraints gc, int row, String label, JComponent field) {
            gc.gridy = row++;
            card.add(Theme.fieldLabel(label), gc);
            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 10, 0);
            card.add(field, gc);
            gc.insets = new Insets(0, 0, 4, 0);
            return row;
        }

        private void reset() {
            nama.setText("");
            lokasi.setText("");
            simpan.setText("");
            deskripsi.setText("");
            kategori.setSelectedIndex(0);
            Theme.clearError(error);
        }

        private void kirim() {
            KategoriItem kat = app.getKategori()[kategori.getSelectedIndex()];
            try {
                if (hilang) {
                    LostReport l = app.laporHilang(user, nama.getText().trim(), kat,
                            lokasi.getText().trim(), deskripsi.getText().trim());
                    String msg = "Laporan hilang berhasil dibuat (ID: " + l.getReportId() + ").";
                    List<FoundReport> cocok = app.getCatalog().cariKecocokan(l);
                    if (!cocok.isEmpty()) {
                        StringBuilder sb = new StringBuilder(msg)
                                .append("\n\nAda ").append(cocok.size()).append(" barang temuan yang mungkin cocok:");
                        for (FoundReport f : cocok) {
                            sb.append("\n[").append(f.getReportId()).append("] ").append(f.getPublicDetails());
                        }
                        msg = sb.toString();
                    }
                    JOptionPane.showMessageDialog(this, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    FoundReport f = app.laporTemuan(user, nama.getText().trim(), kat,
                            lokasi.getText().trim(), simpan.getText().trim(), deskripsi.getText().trim());
                    JOptionPane.showMessageDialog(this,
                            "Laporan temuan berhasil dibuat (ID: " + f.getReportId() + ").",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                }
                reset();
            } catch (DataTidakLengkapException ex) {
                Theme.showError(error, "Data tidak lengkap: " + ex.getMessage());
            }
        }

        @Override
        public void refresh() {
            tanggal.setText(AppController.hariIni());
        }
    }

    // Katalog
    public static class Katalog extends JPanel implements Refreshable {
        private final AppController app;
        private final User user;
        private final JTable table = Theme.table("ID", "Nama Barang", "Kategori", "Tipe", "Tanggal", "Status");
        private final JTextField cari = new JTextField();
        private final JComboBox<String> filterKat = new JComboBox<>();
        private final JComboBox<String> filterTipe = new JComboBox<>(new String[]{"Semua tipe", "Hilang", "Temuan"});
        private final JTextArea detail = new JTextArea(3, 20);
        private final JButton klaimBtn = Theme.primaryButton("Ajukan Klaim", "check");
        private final JLabel hint = Theme.label("Pilih barang temuan untuk mengklaim", Font.PLAIN, 13f, Theme.MUTED);
        private final List<ItemReport> tampil = new ArrayList<>();

        public Katalog(AppController app, User user) {
            this.app = app;
            this.user = user;
            setLayout(new BorderLayout(0, 12));
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());

            filterKat.addItem("Semua kategori");
            for (String k : AppController.NAMA_KATEGORI) {
                filterKat.addItem(k);
            }
            cari.putClientProperty("JTextField.placeholderText", "Cari barang...");
            cari.putClientProperty("JTextField.leadingIcon", Theme.icon("search", 16, Theme.MUTED));
            cari.setPreferredSize(new Dimension(260, 34));

            JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            filters.setOpaque(false);
            filters.add(cari);
            filters.add(filterKat);
            filters.add(filterTipe);
            add(filters, BorderLayout.NORTH);

            Theme.statusColumn(table, 5);
            table.getColumnModel().getColumn(0).setMaxWidth(60);
            add(Theme.scroll(table), BorderLayout.CENTER);

            detail.setEditable(false);
            detail.setLineWrap(true);
            detail.setWrapStyleWord(true);
            detail.setOpaque(false);
            JPanel bottom = new JPanel(new BorderLayout(0, 8));
            bottom.setOpaque(false);
            JPanel dcard = Theme.card();
            dcard.setLayout(new BorderLayout());
            dcard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            dcard.add(detail, BorderLayout.CENTER);
            bottom.add(dcard, BorderLayout.CENTER);
            JPanel act = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
            act.setOpaque(false);
            act.add(hint);
            act.add(klaimBtn);
            bottom.add(act, BorderLayout.SOUTH);
            add(bottom, BorderLayout.SOUTH);

            klaimBtn.setEnabled(false);
            klaimBtn.addActionListener(e -> ajukan());
            table.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    pilihan();
                }
            });
            cari.getDocument().addDocumentListener(new SimpleDocListener(this::refresh));
            filterKat.addActionListener(e -> refresh());
            filterTipe.addActionListener(e -> refresh());
        }

        private ItemReport terpilih() {
            int r = table.getSelectedRow();
            return r >= 0 && r < tampil.size() ? tampil.get(r) : null;
        }

        private void pilihan() {
            ItemReport r = terpilih();
            if (r == null) {
                detail.setText("");
                klaimBtn.setEnabled(false);
                hint.setText("Pilih barang temuan untuk mengklaim");
                return;
            }
            if (r instanceof LostReport l) {
                detail.setText(l.getReportDetails());
                klaimBtn.setEnabled(false);
                hint.setText("Hanya barang temuan yang bisa diklaim");
                return;
            }
            FoundReport f = (FoundReport) r;
            detail.setText(f.getPublicDetails()
                    + "\nDeskripsi ciri-ciri dan lokasi penyimpanan disembunyikan. Sertakan ciri-ciri barang saat mengajukan klaim.");
            if (f.getStatus().equals("Sudah Diklaim")) {
                klaimBtn.setEnabled(false);
                hint.setText("Barang ini sudah diklaim");
            } else if (app.sudahPernahKlaim(user, f)) {
                klaimBtn.setEnabled(false);
                hint.setText("Anda sudah pernah mengajukan klaim untuk barang ini");
            } else {
                klaimBtn.setEnabled(true);
                hint.setText("Siap diklaim");
            }
        }

        private void ajukan() {
            ItemReport r = terpilih();
            if (!(r instanceof FoundReport f)) {
                return;
            }
            Window owner = SwingUtilities.getWindowAncestor(this);
            JDialog dlg = new JDialog(owner, "Ajukan Klaim", Dialog.ModalityType.APPLICATION_MODAL);
            JPanel body = new JPanel(new GridBagLayout());
            body.setBackground(Color.WHITE);
            body.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            int row = 0;

            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 4, 0);
            body.add(Theme.label("Ajukan Klaim Barang Temuan", Font.BOLD, 17f, Theme.NAVY), gc);

            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 14, 0);
            body.add(Theme.label("[" + f.getReportId() + "] " + f.getPublicDetails(), Font.PLAIN, 13f, Theme.MUTED), gc);

            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 4, 0);
            body.add(Theme.fieldLabel("Bukti / ciri-ciri kepemilikan barang (warna, isi, goresan, merek, atau lokasi hilang)"), gc);

            JTextArea buktiArea = new JTextArea(4, 30);
            buktiArea.setLineWrap(true);
            buktiArea.setWrapStyleWord(true);
            JScrollPane sp = new JScrollPane(buktiArea);
            sp.setPreferredSize(new Dimension(420, 96));
            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 8, 0);
            body.add(sp, gc);

            JLabel err = Theme.errorLabel();
            gc.gridy = row++;
            gc.insets = new Insets(0, 0, 10, 0);
            body.add(err, gc);

            JButton batal = Theme.secondaryButton("Batal", null, null);
            JButton kirim = Theme.primaryButton("Kirim Klaim", "check");
            batal.addActionListener(e -> dlg.dispose());
            kirim.addActionListener(e -> {
                try {
                    Claim c = app.ajukanKlaim(user, f, buktiArea.getText().trim());
                    dlg.dispose();
                    refresh();
                    JOptionPane.showMessageDialog(this,
                            "Klaim berhasil diajukan (ID klaim: " + c.getClaimId() + ").\nMenunggu verifikasi admin.",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } catch (KlaimTidakValidException ex) {
                    Theme.showError(err, ex.getMessage());
                }
            });

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            btns.setOpaque(false);
            btns.add(batal);
            btns.add(kirim);
            gc.gridy = row;
            gc.insets = new Insets(0, 0, 0, 0);
            body.add(btns, gc);

            dlg.setContentPane(body);
            dlg.pack();
            dlg.setResizable(false);
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }

        @Override
        public void refresh() {
            ItemReport sebelumnya = terpilih();
            tampil.clear();
            String q = cari.getText().trim().toLowerCase();
            String kat = (String) filterKat.getSelectedItem();
            String tipe = (String) filterTipe.getSelectedItem();
            List<ItemReport> semua = new ArrayList<>();
            if (!"Temuan".equals(tipe)) {
                semua.addAll(app.getCatalog().getLostReports());
            }
            if (!"Hilang".equals(tipe)) {
                semua.addAll(app.getCatalog().getFoundReports());
            }
            Theme.model(table).setRowCount(0);
            for (ItemReport r : semua) {
                if (!q.isEmpty() && !r.getNamaItem().toLowerCase().contains(q)) {
                    continue;
                }
                if (!"Semua kategori".equals(kat) && !r.getKategori().getKategoriNama().equals(kat)) {
                    continue;
                }
                tampil.add(r);
                Theme.model(table).addRow(new Object[]{r.getReportId(), r.getNamaItem(),
                        r.getKategori().getKategoriNama(), r instanceof LostReport ? "Hilang" : "Temuan",
                        r.getDate(), r.getStatus()});
            }
            int idx = tampil.indexOf(sebelumnya);
            if (idx >= 0) {
                table.setRowSelectionInterval(idx, idx);
            } else {
                pilihan();
            }
        }
    }

    // Klaim Saya
    public static class KlaimSaya extends JPanel implements Refreshable {
        private final AppController app;
        private final User user;
        private final JTable laporan = Theme.table("ID", "Barang", "Tipe", "Tanggal", "Status");
        private final JTable klaim = Theme.table("ID Klaim", "Barang", "Bukti Klaim", "Tanggal", "Status");

        public KlaimSaya(AppController app, User user) {
            this.app = app;
            this.user = user;
            setLayout(new GridLayout(2, 1, 0, 16));
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());
            Theme.statusColumn(laporan, 4);
            Theme.statusColumn(klaim, 4);
            laporan.getColumnModel().getColumn(0).setMaxWidth(60);
            klaim.getColumnModel().getColumn(0).setMaxWidth(85);
            add(section("Laporan Saya", laporan));
            add(section("Klaim Saya", klaim));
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
            Theme.model(laporan).setRowCount(0);
            for (ItemReport r : user.viewReports()) {
                Theme.model(laporan).addRow(new Object[]{r.getReportId(), r.getNamaItem(),
                        r instanceof LostReport ? "Hilang" : "Temuan", r.getDate(), r.getStatus()});
            }
            Theme.model(klaim).setRowCount(0);
            for (Claim c : app.klaimUser(user)) {
                Theme.model(klaim).addRow(new Object[]{c.getClaimId(), c.getFoundReport().getNamaItem(),
                        c.getBuktiKepemilikan(), c.getClaimDate(), c.getClaimStatus()});
            }
        }
    }

    // Notifikasi
    public static class Notif extends JPanel implements Refreshable {
        private final User user;
        private final JPanel list = new JPanel();

        public Notif(User user) {
            this.user = user;
            setLayout(new BorderLayout());
            setBackground(Theme.BG);
            setBorder(Theme.pagePadding());
            list.setOpaque(false);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(list, BorderLayout.NORTH);
            JScrollPane sp = new JScrollPane(top);
            sp.setBorder(null);
            sp.setOpaque(false);
            sp.getViewport().setOpaque(false);
            add(sp, BorderLayout.CENTER);
        }

        @Override
        public void refresh() {
            list.removeAll();
            List<Notifikasi> n = user.viewNotifikasi();
            if (n.isEmpty()) {
                list.add(Theme.label("Belum ada notifikasi.", Font.PLAIN, 14f, Theme.MUTED));
            }
            for (int i = n.size() - 1; i >= 0; i--) {
                JPanel card = Theme.card();
                card.setLayout(new BorderLayout(0, 2));
                card.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
                card.add(Theme.label(n.get(i).getPesan(), Font.BOLD, 14f, Theme.TEXT), BorderLayout.CENTER);
                card.add(Theme.label(n.get(i).getDate(), Font.PLAIN, 12f, Theme.MUTED), BorderLayout.SOUTH);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
                list.add(card);
                list.add(Box.createVerticalStrut(8));
            }
            list.revalidate();
            list.repaint();
        }
    }
}
