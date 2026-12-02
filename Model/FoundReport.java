package Model;
public class FoundReport extends ItemReport {
    private String foundDate;
    private String storageLocation;

    public FoundReport(int id, String itemName, String category, String location, String date, String foundDate, String storageLocation) {
        super(id, itemName, category, location, date);
        this.foundDate = foundDate;
        this.storageLocation = storageLocation;
    }   

    public String getFoundDate() {
        return foundDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }
}