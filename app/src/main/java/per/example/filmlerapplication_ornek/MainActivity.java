package per.example.filmlerapplication_ornek;

import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import per.example.filmlerapplication_ornek.databinding.ActivityMainBinding;
import per.example.filmlerapplication_ornek.retrofit.ApiUtils;
import per.example.filmlerapplication_ornek.retrofit.KategoriCevap;
import per.example.filmlerapplication_ornek.retrofit.KategorilerInterface;
import per.example.filmlerapplication_ornek.sqlitedb.DatabaseCopyHelper;
import retrofit2.Call;
import retrofit2.Callback;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Kategoriler> kategorilerArrayList;
    private ActivityMainBinding bind;
    private KategoriAdapter adapter;
    private KategorilerInterface kategorilerInterface;
    private FirebaseDatabase database;
    private DatabaseReference myRefCategory, myRefMovie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());

        setSupportActionBar(bind.toolbar);
        // dbc = new DBConnection(this);

        //* Firebase DB ile ilk bağlantı sağlanıyor.
        database = FirebaseDatabase.getInstance();
        myRefCategory = database.getReference("kategoriler");
        myRefMovie = database.getReference("filmler");

        bind.kategoriRv.setHasFixedSize(true);
        bind.kategoriRv.setLayoutManager(new StaggeredGridLayoutManager(1, StaggeredGridLayoutManager.HORIZONTAL));

        //** KATEGORİ LİSTESİNİ SIFIRDAN YÜKLEME
        kategorilerArrayList = new ArrayList<>();
        adapter = new KategoriAdapter(this, kategorilerArrayList);
        bind.kategoriRv.setAdapter(adapter);

        categoryListFirebase();
    }

    /**
     * Kategori kaydetme işlemi yapılıyor - FIREBASE DB ile
     */
    public void categorySaveFirebase(){

        View v = LayoutInflater.from(MainActivity.this).inflate(R.layout.alert_view_design, null);
        TextInputEditText editKategoriAd = v.findViewById(R.id.editTxtKategoriAd);
        TextInputLayout txtLayoutKategoriAd = v.findViewById(R.id.inputLytKategoriAd);

        AlertDialog.Builder ad = new AlertDialog.Builder(this);
        ad.setTitle("Kategori Ekle");
        ad.setIcon(R.drawable.rounded_add_icon24);
        ad.setView(v);

        try {
            ad.setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {

                    String categoryName = editKategoriAd.getText().toString().trim();

                    if (editKategoriAd.getText().toString().isEmpty()){

                        txtLayoutKategoriAd.setError("Lütfen kategori ismi giriniz.");
                    } else {

                        Kategoriler kategori = new Kategoriler("", categoryName);
                        myRefCategory.push().setValue(kategori);

                        Snackbar.make(v, "Kategori Başarıyla Kaydedildi", Snackbar.LENGTH_LONG).show();
                        adapter.notifyDataSetChanged();
                    }
                }
            });
            ad.setNegativeButton("Vazgeç", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                }
            }).create().show();

        } catch (Exception e){
            Log.e("Kategori Kaydetme HATA", "Firebase ile kategori kaydetme işleminde hata! #1013 - " + e.getMessage().toString());
        }
    }

    /**
     * Film kaydetme işlemi yapılıyor - FIREBASE DB ile
     * Daha sonra tamamlanacak...
     */
    public void movieSaveFirebase(){

        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        bottomSheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View v = LayoutInflater.from(MainActivity.this).inflate(R.layout.bottom_sheet, null);
        bottomSheet.setContentView(v);
        bottomSheet.getWindow().setGravity(Gravity.BOTTOM);
        bottomSheet.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        bottomSheet.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTxt_MovieName = v.findViewById(R.id.editTxtMovieName);
        TextInputEditText txtLayout_MovieName = v.findViewById(R.id.txtLayoutMovieName);
        TextInputEditText editTxt_MovieYear = v.findViewById(R.id.editTxtMovieYear);
        TextInputEditText txtLayout_MovieYear = v.findViewById(R.id.txtLayoutMovieYear);
        TextInputEditText editTxt_Movieimg = v.findViewById(R.id.editTxtMovieimg);
        TextInputEditText txtLayout_Movieimg = v.findViewById(R.id.txtLayoutMovieimg);
        TextInputEditText editTxt_MovieDesc = v.findViewById(R.id.editTxtMovieDesc);
        TextInputEditText txtLayout_MovieDesc = v.findViewById(R.id.txtLayoutMovieDesc);
        Button btnKaydet = v.findViewById(R.id.btnKaydet);

        btnKaydet.setOnClickListener(view -> {


        });
    }

    /**
     * Kayıtlı kategorileri listeleme işlemi yapılıyor - FIREBASE DB ile
     */
    public void categoryListFirebase() {

        myRefCategory.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                kategorilerArrayList.clear();

                for (DataSnapshot d : snapshot.getChildren()) {

                    Kategoriler kategori = d.getValue(Kategoriler.class);
                    kategori.setKategori_id(d.getKey());

                    kategorilerArrayList.add(kategori);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                Log.e("FIREBASE LİSTELEME HATA", "Firebase'den veriler listelenirken hata oluştu." + error);
            }
        });
    }

    /**
     * WEB SERVİS isteğiyle KATEGORİLERİ LİSTELEME - RETROFIT kullanarak
     */
    public void categoryListRetrofit() {

        kategorilerInterface = ApiUtils.getKategorilerInterface();

        try {
            kategorilerInterface.tumKategoriler().enqueue(new Callback<KategoriCevap>() {
                @Override
                public void onResponse(Call<KategoriCevap> call, retrofit2.Response<KategoriCevap> response) {

                    List<Kategoriler> categories = response.body().getKategoriler();
                    adapter = new KategoriAdapter(MainActivity.this, categories);
                    bind.kategoriRv.setAdapter(adapter);
                }

                @Override
                public void onFailure(Call<KategoriCevap> call, Throwable t) {

                    Toast.makeText(getApplicationContext(), "HATA! Kategoriler Yüklenemedi #1009", Toast.LENGTH_LONG).show();
                    Log.e("#1009 Kategori Yükleme Hatası", t.getMessage().toString());
                }
            });

        } catch (Exception e) {

            Log.e("Retrofit - Kategoriler Yüklenemedi!", "#1008 | " + e.getMessage().toString());
        }
    }

    /**
     * WEB SERVİS isteğiyle KATEGORİLERİ LİSTELEME - VOLLEY kullanarak
     */
    public void kategoriListeleVolley() {

        String url = "https://restfuldb.onatsomer.com/filmler";

        StringRequest request = new StringRequest(Request.Method.GET, url + "/tum_kategoriler.php", new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Log.e("KATEGORİ JSON YANITI", response);
                kategorilerArrayList = new ArrayList<>();

                try {
                    JSONObject jsonObject = new JSONObject(response);
                    JSONArray kategoriler = jsonObject.getJSONArray("kategoriler");

                    for (int i = 0; i < kategoriler.length(); i++) {

                        JSONObject k = kategoriler.getJSONObject(i);

                        int kategori_ID = k.getInt("kategori_id");
                        String kategori_Ad = k.getString("kategori_Ad");

                       // Kategoriler kategori = new Kategoriler(kategori_ID, kategori_Ad);
                       // kategorilerArrayList.add(kategori);
                    }

                    adapter = new KategoriAdapter(MainActivity.this, kategorilerArrayList);
                    bind.kategoriRv.setAdapter(adapter);

                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.e("VERİ YÜKLENEMEDİ!", "#1001 " + e.getMessage());
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.e("DİKKAT HATA!!", error.getMessage());
                Toast.makeText(MainActivity.this, "Veriler yüklenirken hata oluştu. #1002", Toast.LENGTH_LONG).show();
            }
        });
        Volley.newRequestQueue(MainActivity.this).add(request);
    }

    /**
     * WEB SERVİS isteğiyle KATEGORİ KAYDETME - VOLLEY ve ALERT DİALOG kullanarak
     */
    void kategoriEkleVolley() {

        String url = "https://restfuldb.onatsomer.com/filmler";

        View v = LayoutInflater.from(MainActivity.this).inflate(R.layout.alert_view_design, null);
        TextInputEditText kategoriAdTxt = v.findViewById(R.id.editTxtKategoriAd);
        TextInputLayout kategoriAdTxtLayout = v.findViewById(R.id.inputLytKategoriAd);

        AlertDialog.Builder ad = new AlertDialog.Builder(MainActivity.this);
        ad.setView(v);
        ad.setIcon(R.drawable.rounded_add_icon24);
        ad.setTitle("Yeni Kategori Ekle");

        ad.setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                String categoryName = kategoriAdTxt.getText().toString().trim();

                StringRequest saveRequest = new StringRequest(Request.Method.POST, url + "/insert_kategori.php", new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.e("KAYDETME CEVABI", response);
                        Toast.makeText(getApplicationContext(), "Kategori başarıyla kaydedildi.", Toast.LENGTH_LONG).show();
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.e("KAYDEDERKEN HATA", error.toString());
                        Toast.makeText(getApplicationContext(), "Kaydetme işleminde beklenmedik hata oldu. #1003", Toast.LENGTH_LONG).show();
                    }
                }) {
                    @Nullable
                    @Override
                    protected Map<String, String> getParams() throws AuthFailureError {

                        Map<String, String> params = new HashMap<>();
                        params.put("kategori_ad", categoryName);
                        return params;
                    }
                };
                Volley.newRequestQueue(MainActivity.this).add(saveRequest);
            }
        });

        ad.setNegativeButton("Vazgeç", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        }).create().show();
    }

    /**
     * Toolbar üzerine harici MENÜ tasarımı oluşturarak içerisine inflate (import) etme.
     *
     * @param menu
     * @return
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    /**
     * Toolbar üzerine yerleştirilen KATEGORİ EKLEME seçeneğinin tıklanma olayı.
     *
     * @param item
     * @return
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.action_categoryMultiOpt) {

            categorySaveFirebase();
        } else if (item.getItemId() == R.id.action_movieAdd) {

        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Eski yöntem olarak SQLİTE ile hazır DB'yi kopyalarak alternatif kullanım.
     */
    public void veritabaniKopyala() {

        DatabaseCopyHelper helper = new DatabaseCopyHelper(this);

        try {
            helper.createDataBase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        helper.openDataBase();
    }
}

/* -------------- SQLITE DB kullanarak kategori KAYDETME işlemi yapılıyor. ---------------

        if (item.getItemId() == R.id.action_kategoriEkle) {
            View v = LayoutInflater.from(this).inflate(R.layout.alert_view_design, null);

            TextInputLayout inputLytKategoriAd = v.findViewById(R.id.inputLytKategoriAd);
            TextInputEditText editTxtKategoriAd = v.findViewById(R.id.editTxtKategoriAd);

            AlertDialog.Builder ad = new AlertDialog.Builder(this);
            ad.setTitle("Yeni Kategori Ekle");
            ad.setView(v);

            ad.setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    String kategoriad = editTxtKategoriAd.getText().toString().trim();

                    if (TextUtils.isEmpty(kategoriad)) {

                        Toast.makeText(MainActivity.this, "Lütfen bu alanı doldurun.", Toast.LENGTH_LONG).show();
                    } else {

                        new KategoriDao().kategoriEkle(dbc, kategoriad);
                        Toast.makeText(getApplicationContext(), "Kategori başarıyla kaydedildi.", Toast.LENGTH_LONG).show();
                    }
                }
            }).show();
        } */