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

    public void sendNotifikasi() {
        System.out.println("NOTIFIKASI: " + pesan + " pada tanggal " + date);
    }
}