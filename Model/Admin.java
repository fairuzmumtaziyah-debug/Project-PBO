package Model;

public class Admin extends User {
    private int adminId;

    public Admin(int adminId, String name, String email) {
        super(adminId, name, email);
        this.adminId = adminId;
    }
}