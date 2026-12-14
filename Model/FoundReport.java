package Model;
public class FoundReport extends ItemReport {
    private String foundDate;
    private String storageLocation;
    private String description;

    public FoundReport(int id, String namaItem, KategoriItem kategori, String location, String date, String foundDate, String storageLocation, String description) {
        super(id, namaItem, kategori, location, date);
        this.foundDate = foundDate;
        this.storageLocation = storageLocation;
        this.description = description;
    }   

    public String getFoundDate() {
        return foundDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String getReportDetails() {
        return "Barang Ditemukan: " + getNamaItem() + ", Lokasi: " + getLocation() + ", Tanggal Ditemukan: " + foundDate + ", Disimpan di: " + storageLocation + ", Deskripsi: " + description;
    }

    public String getPublicDetails() {
        return "Barang Ditemukan: " + getNamaItem() + ", Kategori: " + getKategori().getKategoriNama() + ", Tanggal Ditemukan: " + foundDate;
    }
}