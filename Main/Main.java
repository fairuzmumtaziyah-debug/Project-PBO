package Main;

import Controller.AppController;
import Model.*;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final AppController app = new AppController();
    private static final ItemCatalog catalog = app.getCatalog();

    public static void main(String[] args) {
        System.out.println("=======================================");
        System.out.println(" LOST & FOUND MANAGEMENT SYSTEM ");
        System.out.println("=======================================");

        boolean jalan = true;
        while (jalan) {
            System.out.println("\n1. Masuk sebagai User");
            System.out.println("2. Masuk sebagai Admin");
            System.out.println("0. Keluar");
            int pilih = bacaAngka("Pilih: ");
            switch (pilih) {
                case 1 -> menuUser(login());
                case 2 -> menuAdmin();
                case 0 -> jalan = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
        System.out.println("Terima kasih!");
    }

    private static int bacaAngka(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid.");
            }
        }
    }

    private static String bacaTeks(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    // ini buat login yg di awal-awal entuh
    private static User login() {
        String nama = bacaTeks("Nama: ");
        while (nama.isBlank()) {
            nama = bacaTeks("Nama tidak boleh kosong. Nama: ");
        }
        User ada = app.cariUser(nama);
        if (ada != null) {
            System.out.println("Selamat datang kembali, " + ada.getName() + "!");
            return ada;
        }
        String email = bacaTeks("Email: ");
        User baru = app.buatUser(nama, email);
        System.out.println("Akun dibuat. Selamat datang, " + nama + "!");
        return baru;
    }

    private static KategoriItem pilihKategori() {
        System.out.println("Kategori:");
        for (int i = 0; i < AppController.NAMA_KATEGORI.length; i++) {
            System.out.println((i + 1) + ". " + AppController.NAMA_KATEGORI[i]);
        }
        while (true) {
            int pilih = bacaAngka("Pilih kategori: ");
            if (pilih >= 1 && pilih <= app.getKategori().length) {
                return app.getKategori()[pilih - 1];
            }
            System.out.println("Kategori tidak ada.");
        }
    }

    // ini buat bagian jadi user
    private static void menuUser(User user) {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- Menu User: " + user.getName() + " ---");
            System.out.println("1. Lapor barang hilang");
            System.out.println("2. Lapor barang temuan");
            System.out.println("3. Lihat katalog");
            System.out.println("4. Ajukan klaim");
            System.out.println("5. Status laporan dan klaim saya");
            System.out.println("6. Notifikasi saya");
            System.out.println("0. Kembali");
            int pilih = bacaAngka("Pilih: ");
            switch (pilih) {
                case 1 -> laporHilang(user);
                case 2 -> laporTemuan(user);
                case 3 -> lihatKatalog();
                case 4 -> ajukanKlaim(user);
                case 5 -> lihatStatus(user);
                case 6 -> lihatNotifikasi(user);
                case 0 -> aktif = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void laporHilang(User user) {
        String nama = bacaTeks("Nama barang: ");
        KategoriItem kategori = pilihKategori();
        String lokasi = bacaTeks("Lokasi terakhir terlihat: ");
        String deskripsi = bacaTeks("Deskripsi: ");

        try {
            LostReport laporan = app.laporHilang(user, nama, kategori, lokasi, deskripsi);
            System.out.println("Laporan hilang berhasil dibuat (ID: " + laporan.getReportId() + ").");
            List<FoundReport> cocok = catalog.cariKecocokan(laporan);
            if (!cocok.isEmpty()) {
                System.out.println("Ada " + cocok.size() + " barang temuan yang mungkin cocok:");
                for (FoundReport f : cocok) {
                    System.out.println("  [" + f.getReportId() + "] " + f.getPublicDetails());
                }
            }
        } catch (DataTidakLengkapException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void laporTemuan(User user) {
        String nama = bacaTeks("Nama barang: ");
        KategoriItem kategori = pilihKategori();
        String lokasi = bacaTeks("Lokasi ditemukan: ");
        String simpan = bacaTeks("Barang disimpan di mana: ");
        String deskripsi = bacaTeks("Deskripsi: ");

        try {
            FoundReport laporan = app.laporTemuan(user, nama, kategori, lokasi, simpan, deskripsi);
            System.out.println("Laporan temuan berhasil dibuat (ID: " + laporan.getReportId() + ").");
        } catch (DataTidakLengkapException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void lihatKatalog() {
        System.out.println("\n== Barang Hilang ==");
        if (catalog.getLostReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (LostReport l : catalog.getLostReports()) {
            System.out.println("[" + l.getReportId() + "] " + l.getReportDetails() + " | Status: " + l.getStatus());
        }

        System.out.println("\n== Barang Ditemukan ==");
        if (catalog.getFoundReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (FoundReport f : catalog.getFoundReports()) {
            System.out.println("[" + f.getReportId() + "] " + f.getPublicDetails() + " | Status: " + f.getStatus());
        }
    }

    // ini buat bagian jadi admin ya zi
    private static void menuAdmin() {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- Menu Admin ---");
            System.out.println("1. Lihat klaim yang menunggu");
            System.out.println("2. Verifikasi klaim");
            System.out.println("3. Lihat daftar laporan hilang dan temuan");
            System.out.println("0. Kembali");
            int pilih = bacaAngka("Pilih: ");
            switch (pilih) {
                case 1 -> tampilkanKlaimMenunggu();
                case 2 -> verifikasiKlaim();
                case 3 -> lihatDaftar();
                case 0 -> aktif = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }

    private static void ajukanKlaim(User user) {
        if (catalog.getFoundReports().isEmpty()) {
            System.out.println("Belum ada barang temuan yang bisa diklaim.");
            return;
        }
        System.out.println("\nBarang temuan:");
        for (FoundReport f : catalog.getFoundReports()) {
            System.out.println("[" + f.getReportId() + "] " + f.getPublicDetails() + " | Status: " + f.getStatus());
        }

        int id = bacaAngka("ID barang temuan yang diklaim: ");
        FoundReport target = app.cariTemuan(id);
        if (target == null) {
            System.out.println("ID tidak ditemukan.");
            return;
        }

        try {
            if (target.getStatus().equals("Sudah Diklaim") || app.sudahPernahKlaim(user, target)) {
                app.ajukanKlaim(user, target, "");
                return;
            }
            String bukti = bacaTeks("Bukti/ciri-ciri barang: ");
            Claim claim = app.ajukanKlaim(user, target, bukti);
            System.out.println("Klaim berhasil diajukan (ID klaim: " + claim.getClaimId() + "). Menunggu verifikasi admin.");
        } catch (KlaimTidakValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static boolean tampilkanKlaimMenunggu() {
        List<Claim> menunggu = app.klaimMenunggu();
        for (Claim c : menunggu) {
            System.out.println("[" + c.getClaimId() + "] " + c.getUser().getName()
                    + " mengklaim " + c.getFoundReport().getNamaItem()
                    + " | Tanggal: " + c.getClaimDate()
                    + " | Bukti: " + c.getBuktiKepemilikan());
        }
        if (menunggu.isEmpty()) {
            System.out.println("Tidak ada klaim yang menunggu.");
        }
        return !menunggu.isEmpty();
    }

    private static void lihatDaftar() {
        System.out.println("\n== Barang Hilang ==");
        if (catalog.getLostReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (LostReport l : catalog.getLostReports()) {
            System.out.println("[" + l.getReportId() + "] " + l.getReportDetails() + " | Status: " + l.getStatus());
        }

        System.out.println("\n== Barang Ditemukan ==");
        if (catalog.getFoundReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (FoundReport f : catalog.getFoundReports()) {
            System.out.println("[" + f.getReportId() + "] " + f.getReportDetails() + " | Status: " + f.getStatus());
        }
    }

    private static void verifikasiKlaim() {
        if (!tampilkanKlaimMenunggu()) {
            return;
        }
        int id = bacaAngka("ID klaim: ");
        Claim target = app.cariKlaim(id);
        if (target == null) {
            System.out.println("ID klaim tidak ditemukan.");
            return;
        }

        System.out.println("Detail asli : " + target.getFoundReport().getReportDetails());
        System.out.println("Bukti klaim : " + target.getBuktiKepemilikan());

        String jawab = bacaTeks("Setujui klaim ini? (ya/tidak): ");
        if (!jawab.equalsIgnoreCase("ya") && !jawab.equalsIgnoreCase("tidak")) {
            System.out.println("Dibatalkan, jawab harus ya atau tidak.");
            return;
        }
        try {
            app.verifikasiKlaim(target, jawab.equalsIgnoreCase("ya"));
        } catch (KlaimTidakValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void lihatStatus(User user) {
        System.out.println("\n== Laporan Saya ==");
        if (user.viewReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (ItemReport r : user.viewReports()) {
            System.out.println("[" + r.getReportId() + "] " + r.getNamaItem() + " | Status: " + r.getStatus());
        }

        System.out.println("\n== Klaim Saya ==");
        List<Claim> klaim = app.klaimUser(user);
        if (klaim.isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (Claim c : klaim) {
            System.out.println("[" + c.getClaimId() + "] " + c.getFoundReport().getNamaItem()
                    + " | Bukti: " + c.getBuktiKepemilikan()
                    + " | Tanggal: " + c.getClaimDate() + " | Status: " + c.getClaimStatus());
        }
    }

    private static void lihatNotifikasi(User user) {
        System.out.println("\n== Notifikasi Saya ==");
        if (user.viewNotifikasi().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (Notifikasi n : user.viewNotifikasi()) {
            System.out.println("[" + n.getDate() + "] " + n.getPesan());
        }
    }
}
