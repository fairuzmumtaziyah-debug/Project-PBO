package Model;
public class KategoriItem {
    private int kategoriId;
    private String kategoriNama;

    public KategoriItem(int kategoriId, String kategoriNama) {
        this.kategoriId = kategoriId;
        this.kategoriNama = kategoriNama;
    }

    public String getKategoriNama() {
        return kategoriNama;
    }
}