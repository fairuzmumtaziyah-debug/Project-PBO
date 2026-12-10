package Model;

import java.util.ArrayList;

public class User {
    private int userId;
    private String name;
    private String email;

    private ArrayList<ItemReport> reports;
    private ArrayList<Notifikasi> notifikasiList;

    public User(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.reports = new ArrayList<>();
        this.notifikasiList = new ArrayList<>();
    }

    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public void submitReport(ItemReport report) {
        report.setPelapor(this);
        reports.add(report);
    }

    public ArrayList<ItemReport> viewReports() {
        return reports;
    }

        public void receiveNotifikasi(Notifikasi notifikasi) {
        notifikasiList.add(notifikasi);
        notifikasi.sendNotifikasi();
    }

    public ArrayList<Notifikasi> viewNotifikasi() {
        return notifikasiList;
    }
}