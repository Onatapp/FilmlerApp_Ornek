package per.example.filmlerapplication_ornek;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Filmler implements Serializable {
    @SerializedName("film_id")
    @Expose
    private String film_id;
    @SerializedName("film_ad")
    @Expose
    private String film_ad;
    @SerializedName("film_yil")
    @Expose
    private int film_yil;
    @SerializedName("film_resim")
    @Expose
    private String film_resim;
    @SerializedName("film_aciklama")
    @Expose
    private String film_aciklama;
    @SerializedName("kategoriler")
    @Expose
    private String kategori_ad;
    @SerializedName("yonetmenler")
    @Expose
    private String yonetmen_ad;

    public Filmler() {
    }

    public Filmler(String film_id, String film_ad, int film_yil, String film_resim, String film_aciklama, String kategori_ad, String yonetmen_ad) {
        this.film_id = film_id;
        this.film_ad = film_ad;
        this.film_yil = film_yil;
        this.film_resim = film_resim;
        this.film_aciklama = film_aciklama;
        this.kategori_ad = kategori_ad;
        this.yonetmen_ad = yonetmen_ad;
    }

    public String getFilm_id() {
        return film_id;
    }

    public void setFilm_id(String film_id) {
        this.film_id = film_id;
    }

    public String getFilm_ad() {
        return film_ad;
    }

    public void setFilm_ad(String film_ad) {
        this.film_ad = film_ad;
    }

    public int getFilm_yil() {
        return film_yil;
    }

    public void setFilm_yil(int film_yil) {
        this.film_yil = film_yil;
    }

    public String getFilm_resim() {
        return film_resim;
    }

    public void setFilm_resim(String film_resim) {
        this.film_resim = film_resim;
    }

    public String getFilm_aciklama() {
        return film_aciklama;
    }

    public void setFilm_aciklama(String film_aciklama) {
        this.film_aciklama = film_aciklama;
    }

    public String getKategori_ad() {
        return kategori_ad;
    }

    public void setKategori_ad(String kategori_ad) {
        this.kategori_ad = kategori_ad;
    }

    public String getYonetmen_ad() {
        return yonetmen_ad;
    }

    public void setYonetmen_ad(String yonetmen_ad) {
        this.yonetmen_ad = yonetmen_ad;
    }
}