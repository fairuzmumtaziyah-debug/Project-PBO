package Model;

public class User {
    private int userId;
    private String name;
    private String email;

    public User(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

<<<<<<< Updated upstream
    public void submitReport() {
        System.out.println(name + " membuat laporan.");
    }

    public void viewReport() {
        System.out.println("Melihat daftar laporan.");
    }

=======
>>>>>>> Stashed changes
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
<<<<<<< Updated upstream
}
=======
}
>>>>>>> Stashed changes
