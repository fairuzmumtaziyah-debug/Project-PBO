package Model;

public abstract class ItemReport {
    private int reportId;
    private String namaItem;
    private KategoriItem kategori;
    private String location;
    private String date;
    private String status;
    private User pelapor;

    public ItemReport(int reportId, String namaItem, KategoriItem kategori, String location, String date) {
        this.reportId = reportId;
        this.namaItem = namaItem;
        this.kategori = kategori;
        this.location = location;
        this.date = date;
        this.status = "Menunggu";
    }

    public User getPelapor() {
        return pelapor;
    }

    public int getReportId() {
        return reportId;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public KategoriItem getKategori() {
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

    public void setPelapor(User pelapor) {
        this.pelapor = pelapor;
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    public abstract String getReportDetails();
}