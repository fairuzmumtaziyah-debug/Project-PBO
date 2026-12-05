package Main;

import Model.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final ArrayList<User> users = new ArrayList<>();

    private static int userId = 1;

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
        String email = bacaTeks("Email: ");
        User baru = new User(userId++, nama, email);
        users.add(baru);
        System.out.println("Akun dibuat. Selamat datang, " + nama + "!");
        return baru;
    }
    //ini buat bagian jadi user
    private static void menuUser(User user) {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- Menu User: " + user.getName() + " ---");
            System.out.println("0. Kembali");
            int pilih = bacaAngka("Pilih: ");
            switch (pilih) {
                case 0 -> aktif = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }
    //ini buat bagian jadi admin ya zi
    private static void menuAdmin() {
        boolean aktif = true;
        while (aktif) {
            System.out.println("\n--- Menu Admin ---");
            System.out.println("0. Kembali");
            int pilih = bacaAngka("Pilih: ");
            switch (pilih) {
                case 0 -> aktif = false;
                default -> System.out.println("Pilihan tidak valid.");
            }
        }
    }
}