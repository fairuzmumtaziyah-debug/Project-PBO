package Model;

import java.util.ArrayList;

public class User {
    private int userId;
    private String name;
    private String email;

    private ArrayList<ItemReport> itemReports;

    public User(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.itemReports = new ArrayList<>();
    }
}