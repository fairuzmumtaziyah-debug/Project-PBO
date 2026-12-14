package Model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Admin implements Verifiable {
    private int adminId;
    private String name;
    private int notifCounter = 1;

    public Admin(int adminId, String name) {
        this.adminId = adminId;
        this.name = name;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getName() {
        return name;
    }

    @Override
    public void verifyClaim(Claim claim, boolean approved) {
        if (!claim.getClaimStatus().equals("Menunggu")) {
            throw new KlaimTidakValidException("Klaim ini sudah diproses.");
        }
        if (approved && claim.getFoundReport().getStatus().equals("Sudah Diklaim")) {
            throw new KlaimTidakValidException("Barang ini sudah diklaim.");
        }

        String namaBarang = claim.getFoundReport().getNamaItem();
        String pesan;

        if (approved) {
            claim.updateClaimStatus("Disetujui");
            claim.getFoundReport().updateStatus("Sudah Diklaim");
            pesan = "Klaim #" + claim.getClaimId() + " untuk " + namaBarang + " disetujui.";
        } else {
            claim.updateClaimStatus("Ditolak");
            pesan = "Klaim #" + claim.getClaimId() + " untuk " + namaBarang + " ditolak.";
        }

        kirimNotifikasi(claim.getUser(), pesan);
    }

    public void updateStatus(ItemReport report, String status) {
        report.updateStatus(status);
    }

    private void kirimNotifikasi(User user, String pesan) {
        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        Notifikasi notif = new Notifikasi(notifCounter++, pesan, tanggal);
        user.receiveNotifikasi(notif);
    }
}