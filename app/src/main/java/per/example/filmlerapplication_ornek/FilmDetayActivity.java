package per.example.filmlerapplication_ornek;

import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

import per.example.filmlerapplication_ornek.databinding.ActivityFilmDetayBinding;

public class FilmDetayActivity extends AppCompatActivity {
    private Filmler film;
    private ActivityFilmDetayBinding bind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityFilmDetayBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());


        film = (Filmler) getIntent().getSerializableExtra("filmBilgi");

        bind.txtFilmAd.setText(film.getFilm_ad());
        bind.txtFilmYil.setText(String.valueOf(film.getFilm_yil()));
        bind.txtFilmYonetmen.setText(film.getYonetmen_ad());

        //* Picasso kütüphanesiyle dinamik şekilde online veritabanından resim yükleme yöntemi.
        String url = "https://restfuldb.onatsomer.com/webservices-site/images/" + film.getFilm_resim();
        Picasso.get().load(url).resize(800, 1080).into(bind.imgDetayResim);

        if (TextUtils.isEmpty(bind.txtFilmAciklama.toString())) {
            bind.txtFilmAciklama.setText("Film Açıklaması Bulunamadı.");
        } else {
            bind.txtFilmAciklama.setText(film.getFilm_aciklama());
        }
    }
}

// imgFilmResim.setImageResource(getResources().getIdentifier(film.getFilm_Resim(), "drawable", getPackageName()));