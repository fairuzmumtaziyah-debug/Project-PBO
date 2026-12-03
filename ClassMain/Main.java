package ClassMain;

import Model.*;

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

    System.out.println("\nProgram berhasil dijalankan!");
}
}