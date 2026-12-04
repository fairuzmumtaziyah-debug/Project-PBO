package Model;
public class FoundReport extends ItemReport {
    private String foundDate;
    private String storageLocation;

    public FoundReport(int id, String namaItem, KategoriItem kategori, String location, String date, String foundDate, String storageLocation) {
        super(id, namaItem, kategori, location, date);
        this.foundDate = foundDate;
        this.storageLocation = storageLocation;
    }   

    public String getFoundDate() {
        return foundDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    @Override
    public String getReportDetails() {
        return "Barang Ditemukan: " + getNamaItem() + ", Lokasi: " + getLocation() + ", Tanggal Ditemukan: " + foundDate + ", Disimpan di: " + storageLocation;
    }
}