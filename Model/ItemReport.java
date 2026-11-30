package Model;
public class ItemReport {
    private int reportId;
    private String itemName;
    private String category;
    private String location;
    private String date;
    private String status;

    public ItemReport(int reportId, String itemName, String category, String location, String date) {
        this.reportId = reportId;
        this.itemName = itemName;
        this.category = category;
        this.location = location;
        this.date = date;
        this.status = "Pending";
    }
}