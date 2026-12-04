package Model;
public class KategoriItem {
    private int kategoriId;
    private String kategoriNama;

    public KategoriItem(int kategoriId, String kategoriNama) {
        this.kategoriId = kategoriId;
        this.kategoriNama = kategoriNama;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public String getKategoriNama() {
        return kategoriNama;
    }

    public void setKategoriNama(String kategoriNama) {
        this.kategoriNama = kategoriNama;
    }
}