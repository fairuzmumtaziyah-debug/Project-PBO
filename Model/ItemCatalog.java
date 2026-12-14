package Model;

import java.util.ArrayList;
import java.util.List;

public class ItemCatalog {
    private ArrayList<LostReport> lostReports = new ArrayList<>();
    private ArrayList<FoundReport> foundReports = new ArrayList<>();
    private ArrayList<Claim> claims = new ArrayList<>();

    public void addLostReport(LostReport report) throws DataTidakLengkapException {
        validasi(report);
        lostReports.add(report);
    }

    public void addFoundReport(FoundReport report) throws DataTidakLengkapException {
        validasi(report);
        foundReports.add(report);
    }

    public void addClaim(Claim claim) {
        if (claim == null) {
            throw new KlaimTidakValidException("Klaim tidak boleh kosong.");
        }
        if (!foundReports.contains(claim.getFoundReport())) {
            throw new KlaimTidakValidException("Barang temuan tidak terdaftar di katalog.");
        }
        if (claim.getFoundReport().getStatus().equals("Sudah Diklaim")) {
            throw new KlaimTidakValidException("Barang ini sudah diklaim.");
        }
        if (sudahPernahKlaim(claim.getUser(), claim.getFoundReport())) {
            throw new KlaimTidakValidException("Anda sudah pernah mengajukan klaim untuk barang ini.");
        }
        if (claim.getBuktiKepemilikan() == null || claim.getBuktiKepemilikan().isBlank()) {
            throw new KlaimTidakValidException("Bukti atau ciri-ciri barang wajib diisi.");
        }
        claims.add(claim);
    }

    public boolean sudahPernahKlaim(User user, FoundReport foundReport) {
        if (user == null || foundReport == null) {
            return false;
        }
        for (Claim existing : claims) {
            boolean userSama = existing.getUser() == user
                    || (existing.getUser() != null && existing.getUser().getUserId() == user.getUserId());
            boolean barangSama = existing.getFoundReport() == foundReport
                    || (existing.getFoundReport() != null
                        && existing.getFoundReport().getReportId() == foundReport.getReportId());
            if (userSama && barangSama) {
                return true;
            }
        }
        return false;
    }

    private void validasi(ItemReport report) throws DataTidakLengkapException {
        if (report == null) {
            throw new DataTidakLengkapException("Laporan tidak boleh kosong.");
        }
        if (report.getNamaItem() == null || report.getNamaItem().isBlank()) {
            throw new DataTidakLengkapException("Nama item wajib diisi.");
        }
        if (report.getLocation() == null || report.getLocation().isBlank()) {
            throw new DataTidakLengkapException("Lokasi wajib diisi.");
        }
        if (report.getKategori() == null) {
            throw new DataTidakLengkapException("Kategori wajib diisi.");
        }
    }

    public List<FoundReport> cariKecocokan(LostReport lost) {
        List<FoundReport> hasil = new ArrayList<>();
        for (FoundReport found : foundReports) {
            if (found.getStatus().equals("Sudah Diklaim")) {
                continue; 
            }
            boolean namaSama = found.getNamaItem().equalsIgnoreCase(lost.getNamaItem());
            boolean kategoriSama = found.getKategori() == lost.getKategori();
            boolean lokasiSama = found.getLocation().equalsIgnoreCase(lost.getLocation());
            if (namaSama || (kategoriSama && lokasiSama)) {
                hasil.add(found);
            }
        }
        return hasil;
    }

    public List<LostReport> getLostReports() { return lostReports; }
    public List<FoundReport> getFoundReports() { return foundReports; }
    public List<Claim> getClaims() { return claims; }
}