package Model;

public class LostReport extends ItemReport {
    private String lastSeenDate;
    private String description;

    public LostReport(int id, String itemName, String category, String location, String date, String lastSeenDate, String description) {
        super(id, itemName, category, location, date);
        this.lastSeenDate = lastSeenDate;
        this.description = description;
    }
}