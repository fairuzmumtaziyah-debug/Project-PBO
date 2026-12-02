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
}