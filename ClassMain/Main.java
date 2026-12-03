package ClassMain;

import model.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=======================================");
        System.out.println(" LOST & FOUND MANAGEMENT SYSTEM ");
        System.out.println("=======================================");

        KategoriItem kategori = new KategoriItem("C01", "Elektronik");

        LostReport lostReport = new LostReport("R001", "Laptop LOQ",kategori, "Gedung Desar", "03-12-2026", "03-12-2026", "Laptop berwarna abu-abu");

    System.out.println("\nDetail Laporan: ");
    System.out.println(lostReport.getReportDetails());

    System.out.println("\nProgram berhasil dijalankan!");
}
}