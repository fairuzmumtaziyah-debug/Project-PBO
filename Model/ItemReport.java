package Model;

public abstract class ItemReport {
    private int reportId;
    private String namaItem;
    private kategoriItem kategori;
    private String location;
    private String date;
    private String status;

    public ItemReport(int reportId, String namaItem, kategoriItem kategori, String location, String date) {
        this.reportId = reportId;
        this.namaItem = namaItem;
        this.kategori = kategori;
        this.location = location;
        this.date = date;
        this.status = "Menunggu";
    }

    public int getReportId() {
        return reportId;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public kategoriItem getKategori() {
        return kategori;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    public abstract String getReportDetails();
}