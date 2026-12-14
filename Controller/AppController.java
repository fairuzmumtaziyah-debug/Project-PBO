package Controller;

import Model.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Menyimpan state aplikasi dan logika bersama yang dipakai oleh CLI maupun GUI.

public class AppController {
    public static final String[] NAMA_KATEGORI = {"Elektronik", "Aksesori", "Dokumen", "Perlengkapan"};

    private final ArrayList<User> users = new ArrayList<>();
    private final ItemCatalog catalog = new ItemCatalog();
    private final Admin admin = new Admin(1, "Admin");
    private final KategoriItem[] kategori = new KategoriItem[NAMA_KATEGORI.length];

    private int userId = 1;
    private int reportId = 1;
    private int claimId = 1;

    public AppController() {
        for (int i = 0; i < NAMA_KATEGORI.length; i++) {
            kategori[i] = new KategoriItem(i + 1, NAMA_KATEGORI[i]);
        }
    }

    public static String hariIni() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    // ---------- data dasar ----------
    public ItemCatalog getCatalog() { return catalog; }
    public Admin getAdmin() { return admin; }
    public KategoriItem[] getKategori() { return kategori; }

    // ---------- user ----------
    public User cariUser(String nama) {
        for (User u : users) {
            if (u.getName().equalsIgnoreCase(nama)) {
                return u;
            }
        }
        return null;
    }

    public User buatUser(String nama, String email) {
        User baru = new User(userId++, nama, email);
        users.add(baru);
        return baru;
    }

    // ---------- laporan ----------
    public LostReport laporHilang(User user, String nama, KategoriItem kat, String lokasi, String deskripsi)
            throws DataTidakLengkapException {
        LostReport laporan = new LostReport(reportId, nama, kat, lokasi, hariIni(), hariIni(), deskripsi);
        catalog.addLostReport(laporan);
        reportId++;
        user.submitReport(laporan);
        return laporan;
    }

    public FoundReport laporTemuan(User user, String nama, KategoriItem kat, String lokasi, String simpan,
                                   String deskripsi) throws DataTidakLengkapException {
        FoundReport laporan = new FoundReport(reportId, nama, kat, lokasi, hariIni(), hariIni(), simpan, deskripsi);
        catalog.addFoundReport(laporan);
        reportId++;
        user.submitReport(laporan);
        return laporan;
    }

    public FoundReport cariTemuan(int id) {
        for (FoundReport f : catalog.getFoundReports()) {
            if (f.getReportId() == id) {
                return f;
            }
        }
        return null;
    }

    // ---------- klaim ----------
    public Claim ajukanKlaim(User user, FoundReport target, String buktiKepemilikan) {
        Claim claim = new Claim(claimId, hariIni(), user, target, buktiKepemilikan);
        claim.submitClaim();
        catalog.addClaim(claim);
        claimId++;
        return claim;
    }

    public boolean sudahPernahKlaim(User user, FoundReport target) {
        return catalog.sudahPernahKlaim(user, target);
    }

    public Claim cariKlaim(int id) {
        for (Claim c : catalog.getClaims()) {
            if (c.getClaimId() == id) {
                return c;
            }
        }
        return null;
    }

    public List<Claim> klaimMenunggu() {
        List<Claim> hasil = new ArrayList<>();
        for (Claim c : catalog.getClaims()) {
            if (c.getClaimStatus().equals("Menunggu")) {
                hasil.add(c);
            }
        }
        return hasil;
    }

    public List<Claim> klaimUser(User user) {
        List<Claim> hasil = new ArrayList<>();
        for (Claim c : catalog.getClaims()) {
            if (c.getUser() == user) {
                hasil.add(c);
            }
        }
        return hasil;
    }

    public void verifikasiKlaim(Claim claim, boolean setuju) {
        admin.verifyClaim(claim, setuju); // bisa melempar KlaimTidakValidException
        if (setuju) {
            FoundReport found = claim.getFoundReport();
            sinkronkanBarangHilang(found);
            for (Claim lain : catalog.getClaims()) {
                if (lain != claim && lain.getFoundReport() == found && lain.getClaimStatus().equals("Menunggu")) {
                    admin.verifyClaim(lain, false);
                }
            }
        }
    }


    private void sinkronkanBarangHilang(FoundReport found) {
        for (LostReport lost : catalog.getLostReports()) {
            if (!lost.getStatus().equals("Menunggu")) {
                continue;
            }
            boolean namaSama = lost.getNamaItem().equalsIgnoreCase(found.getNamaItem());
            boolean kategoriSama = lost.getKategori() == found.getKategori();
            boolean lokasiSama = lost.getLocation().equalsIgnoreCase(found.getLocation());
            if (namaSama || (kategoriSama && lokasiSama)) {
                lost.updateStatus("Sudah Diklaim");
            }
        }
    }
}
