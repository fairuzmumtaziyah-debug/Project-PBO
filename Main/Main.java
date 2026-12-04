package Main;

import Model.*;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=======================================");
        System.out.println(" LOST & FOUND MANAGEMENT SYSTEM ");
        System.out.println("=======================================");

        KategoriItem kategori = new KategoriItem(1, "Elektronik");

        LostReport lostReport = new LostReport(101, "Laptop LOQ",kategori , "Gedung Desar", "03-12-2026", "03-12-2026", "Laptop berwarna abu-abu");
        FoundReport foundReport = new FoundReport(201, "Laptop LOQ", kategori, "Gedung Desar", "03-12-2026", "03-12-2026", "Laptop ditemukan di ruang kelas");

    System.out.println("\nDetail Laporan: ");
    System.out.println(lostReport.getReportDetails());
    System.out.println(foundReport.getReportDetails());
    
    ItemCatalog catalog = new ItemCatalog();
    try {
        catalog.addLostReport(lostReport);
        catalog.addFoundReport(foundReport);
        System.out.println("\nLaporan berhasil ditambahkan ke katalog.");
    } catch (DataTidakLengkapException e) {
        System.out.println("Error: " + e.getMessage());
    }
    List<FoundReport> cocok = catalog.cariKecocokan(lostReport);
    System.out.println("\nBarang temuan yang cocok: " + cocok.size());
    for (FoundReport f : cocok) {
        System.out.println("- " + f.getReportDetails());
    }
    try {
        LostReport kosong = new LostReport(102, "", kategori, "", "03-12-2026", "03-12-2026", "-");
        catalog.addLostReport(kosong);
    } catch (DataTidakLengkapException e) {
        System.out.println("\nError: " + e.getMessage());
    }

    //ini yg buat notif y
        User user = new User(1, "Budi", "budi@mail.com");
        Admin admin = new Admin(1, "Admin Satu");

        Claim claim = new Claim(1, "04-12-2026", user, foundReport);
        claim.submitClaim();

        try {
            catalog.addClaim(claim);
            admin.verifyClaim(claim, true);
            System.out.println("Status laporan temuan: " + foundReport.getStatus());
        } catch (KlaimTidakValidException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try {
            Claim claim2 = new Claim(2, "04-12-2026", user, foundReport);
            catalog.addClaim(claim2);
        } catch (KlaimTidakValidException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("Jumlah notifikasi user: " + user.viewNotifikasi().size());

    System.out.println("\nProgram berhasil dijalankan!");
}
}