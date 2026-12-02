package Model;

public class Notifikasi {
    private int notifikasiId;
    private String pesan;
    private String date;

    public Notifikasi(int notifikasiId, String pesan, String date) {
        this.notifikasiId = notifikasiId;
        this.pesan = pesan;
        this.date = date;
    }

    public int getNotifikasiId() {
        return notifikasiId;
    }

    public String getPesan() {
        return pesan;
    }

    public String getDate() {
        return date;
    }

    public void sendNotifikasi() {
        System.out.println("Notifikasi: " + pesan);
    }
}