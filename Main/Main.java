package Main;

import Model.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final ArrayList<User> users = new ArrayList<>();

    private static int userId = 1;
    private static final ItemCatalog catalog = new ItemCatalog();
    private static final Admin admin = new Admin(1, "Admin");

    private static final String[] NAMA_KATEGORI = {"Elektronik", "Aksesori", "Dokumen", "Perlengkapan"};
    private static final KategoriItem[] KATEGORI = new KategoriItem[NAMA_KATEGORI.length];

    private static int reportId = 1;
    private static int claimId = 1;

    static {
        for (int i = 0; i < NAMA_KATEGORI.length; i++) {
            KATEGORI[i] = new KategoriItem(i + 1, NAMA_KATEGORI[i]);
        }
    }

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
    //ini buat login yg di awalawal entuh
    
    private static User login() {
        String nama = bacaTeks("Nama: ");

        while (nama.isBlank()) {
            nama = bacaTeks("Nama tidak boleh kosong. Nama: ");
        }

        for (User u : users) {
            if (u.getName().equalsIgnoreCase(nama)) {
                System.out.println("Selamat datang kembali, " + u.getName() + "!");
                return u;
            }
        }

        String email;
        while (true) {
            email = bacaTeks("Email: ");

            if (email.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$")) {
                break;
            } else {
                System.out.println("Email tidak valid!");
                System.out.println("Gunakan format email @gmail.com");
            }
        }

        User baru = new User(userId++, nama, email);
        users.add(baru);

        System.out.println("Akun berhasil dibuat. Selamat datang, " + nama + "!");
        return baru;
    }

    
    private static String hariIni() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    private static KategoriItem pilihKategori() {
        System.out.println("Kategori:");
        for (int i = 0; i < NAMA_KATEGORI.length; i++) {
            System.out.println((i + 1) + ". " + NAMA_KATEGORI[i]);
        }
        while (true) {
            int pilih = bacaAngka("Pilih kategori: ");
            if (pilih >= 1 && pilih <= KATEGORI.length) {
                return KATEGORI[pilih - 1];
            }
            System.out.println("Kategori tidak ada.");
        }
    }

    //ini buat bagian jadi user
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

        LostReport laporan = new LostReport(reportId, nama, kategori, lokasi, hariIni(), hariIni(), deskripsi);
        try {
            catalog.addLostReport(laporan);
            reportId++;
            user.submitReport(laporan);
            System.out.println("Laporan hilang berhasil dibuat (ID: " + laporan.getReportId() + ").");
            List<FoundReport> cocok = catalog.cariKecocokan(laporan);
            if (!cocok.isEmpty()) {
                System.out.println("Ada " + cocok.size() + " barang temuan yang mungkin cocok:");
                for (FoundReport f : cocok) {
                    System.out.println("  [" + f.getReportId() + "] " + f.getReportDetails());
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

        FoundReport laporan = new FoundReport(reportId, nama, kategori, lokasi, hariIni(), hariIni(), simpan, deskripsi);
        try {
            catalog.addFoundReport(laporan);
            reportId++;
            user.submitReport(laporan);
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
    }

    //ini buat bagian jadi admin ya zi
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
            System.out.println("[" + f.getReportId() + "] " + f.getNamaItem() + " | Status: " + f.getStatus());
        }

        int id = bacaAngka("ID barang temuan yang diklaim: ");
        FoundReport target = null;
        for (FoundReport f : catalog.getFoundReports()) {
            if (f.getReportId() == id) {
                target = f;
            }
        }
        if (target == null) {
            System.out.println("ID tidak ditemukan.");
            return;
        }

        Claim claim = new Claim(claimId, hariIni(), user, target);
        claim.submitClaim();
        try {
            catalog.addClaim(claim);
            claimId++;
            System.out.println("Klaim berhasil diajukan (ID klaim: " + claim.getClaimId() + "). Menunggu verifikasi admin.");
        } catch (KlaimTidakValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static boolean tampilkanKlaimMenunggu() {
        boolean ada = false;
        for (Claim c : catalog.getClaims()) {
            if (c.getClaimStatus().equals("Menunggu")) {
                ada = true;
                System.out.println("[" + c.getClaimId() + "] " + c.getUser().getName()
                        + " mengklaim " + c.getFoundReport().getNamaItem()
                        + " | Tanggal: " + c.getClaimDate());
            }
        }
        if (!ada) {
            System.out.println("Tidak ada klaim yang menunggu.");
        }
        return ada;
    }

    private static void lihatDaftar() {
        System.out.println("\n== Barang Hilang ==");
        if (catalog.getLostReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (LostReport l : catalog.getLostReports()) {
            String namaUser = l.getPelapor() != null ? l.getPelapor().getName() : "Tidak diketahui";
            System.out.println("[" + l.getReportId() + "] " + l.getReportDetails() + " | Status: " + l.getStatus() + " | Pelapor: " + namaUser);
        }

        System.out.println("\n== Barang Ditemukan ==");
        if (catalog.getFoundReports().isEmpty()) {
            System.out.println("(belum ada)");
        }
        for (FoundReport f : catalog.getFoundReports()) {
            String namaUser = f.getPelapor() != null ? f.getPelapor().getName() : "Tidak diketahui";
            System.out.println("[" + f.getReportId() + "] " + f.getReportDetails() + " | Status: " + f.getStatus() + " | Pelapor: " + namaUser);
        }
    }

    private static void verifikasiKlaim() {
        if (!tampilkanKlaimMenunggu()) {
            return;
        }
        int id = bacaAngka("ID klaim: ");
        Claim target = null;
        for (Claim c : catalog.getClaims()) {
            if (c.getClaimId() == id) {
                target = c;
            }
        }
        if (target == null) {
            System.out.println("ID klaim tidak ditemukan.");
            return;
        }

        String jawab = bacaTeks("Setujui klaim ini? (ya/tidak): ");
        if (!jawab.equalsIgnoreCase("ya") && !jawab.equalsIgnoreCase("tidak")) {
            System.out.println("Dibatalkan, jawab harus ya atau tidak.");
            return;
        }
        try {
            admin.verifyClaim(target, jawab.equalsIgnoreCase("ya"));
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
        boolean ada = false;
        for (Claim c : catalog.getClaims()) {
            if (c.getUser() == user) {
                ada = true;
                System.out.println("[" + c.getClaimId() + "] " + c.getFoundReport().getNamaItem()
                        + " | Tanggal: " + c.getClaimDate() + " | Status: " + c.getClaimStatus());
            }
        }
        if (!ada) {
            System.out.println("(belum ada)");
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