package Model;

public class LostReport extends ItemReport {
    private String lastSeenDate;
    private String description;

    public LostReport(int reportId, String namaItem, kategoriItem category, String location, String date, String lastSeenDate, String description) {

        super(reportId, namaItem, category, location, date);
        this.lastSeenDate = lastSeenDate;
        this.description = description;
    }

    public String getLastSeenDate() {
        return lastSeenDate;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String getReportDetails() {
        return "Barang Hilang: " + getNamaItem() + ", Lokasi: " + getLocation() + ", Terakhir Dilihat: " + lastSeenDate + ", Deskripsi: " + description; 
    }
}