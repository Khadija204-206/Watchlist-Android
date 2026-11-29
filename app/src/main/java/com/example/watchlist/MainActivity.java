package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/*
 * Projet        : Watchlist - Application mobile de gestion des films et séries
 * Fichier       : MainActivity.java
 * Description   : Liste principale, filtrage, recherche, menu d'options et cycle de vie
 * Responsable(s):
 * - NASSIF Asmaa
 * - NOURI Imane
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lifecycle_Main";
    private final List<Media> allMedia = new ArrayList<>();
    private final List<Media> displayedMedia = new ArrayList<>();
    private MediaAdapter adapter;
    private EditText etSearch;
    private Spinner spFilterType, spFilterStatus;
    private TextView tvEmptyList;
    private String currentUsername = "Utilisateur";
    private int nextId = 5;

    private final ActivityResultLauncher<Intent> formLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String mode = data.getStringExtra("mode");
                    int id = data.getIntExtra("id", -1);
                    String title = data.getStringExtra("title");
                    String type = data.getStringExtra("type");
                    String genre = data.getStringExtra("genre");
                    String status = data.getStringExtra("status");
                    float rating = data.getFloatExtra("rating", 0f);
                    String date = data.getStringExtra("releaseDate");
                    String reminder = data.getStringExtra("reminderTime");
                    boolean fav = data.getBooleanExtra("favorite", false);
                    String synopsis = data.getStringExtra("synopsis");

                    if ("EDIT".equals(mode)) {
                        for (Media m : allMedia) {
                            if (m.getId() == id) {
                                m.setTitle(title);
                                m.setType(type);
                                m.setGenre(genre);
                                m.setStatus(status);
                                m.setRating(rating);
                                m.setReleaseDate(date);
                                m.setReminderTime(reminder);
                                m.setFavorite(fav);
                                m.setSynopsis(synopsis);
                                break;
                            }
                        }
                    } else {
                        allMedia.add(new Media(nextId++, title, type, genre, status,
                                rating, date, reminder, fav, synopsis));
                    }
                    applyFilters();
                }
            }
    );

    private final ActivityResultLauncher<Intent> detailsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    int id = data.getIntExtra("id", -1);
                    boolean deleted = data.getBooleanExtra("deleted", false);

                    if (deleted) {
                        for (int i = 0; i < allMedia.size(); i++) {
                            if (allMedia.get(i).getId() == id) {
                                allMedia.remove(i);
                                break;
                            }
                        }
                    } else {
                        String newStatus = data.getStringExtra("status");
                        boolean newFav = data.getBooleanExtra("favorite", false);
                        for (Media m : allMedia) {
                            if (m.getId() == id) {
                                if (data.getBooleanExtra("modified", false)) {
                                    String t = data.getStringExtra("title");
                                    String ty = data.getStringExtra("type");
                                    String g = data.getStringExtra("genre");
                                    float r = data.getFloatExtra("rating", m.getRating());
                                    String d = data.getStringExtra("releaseDate");
                                    String rem = data.getStringExtra("reminderTime");
                                    String syn = data.getStringExtra("synopsis");

                                    if (t != null) m.setTitle(t);
                                    if (ty != null) m.setType(ty);
                                    if (g != null) m.setGenre(g);
                                    m.setRating(r);
                                    if (d != null) m.setReleaseDate(d);
                                    if (rem != null) m.setReminderTime(rem);
                                    if (syn != null) m.setSynopsis(syn);
                                }
                                if (newStatus != null) m.setStatus(newStatus);
                                m.setFavorite(newFav);
                                break;
                            }
                        }
                    }
                    applyFilters();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);

        String userExtra = getIntent().getStringExtra("username");
        if (userExtra != null && !userExtra.isEmpty()) {
            currentUsername = userExtra;
        }

        etSearch = findViewById(R.id.etSearch);
        spFilterType = findViewById(R.id.spFilterType);
        spFilterStatus = findViewById(R.id.spFilterStatus);
        ListView lvMedia = findViewById(R.id.lvMedia);
        tvEmptyList = findViewById(R.id.tvEmptyList);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddMedia);

        seedMockData();
        displayedMedia.addAll(allMedia);
        adapter = new MediaAdapter(this, displayedMedia);
        lvMedia.setAdapter(adapter);

        setupSpinners();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        lvMedia.setOnItemClickListener((parent, view, position, id) -> {
            Media selected = displayedMedia.get(position);
            Intent intent = new Intent(MainActivity.this, MediaDetailsActivity.class);
            intent.putExtra("id", selected.getId());
            intent.putExtra("title", selected.getTitle());
            intent.putExtra("type", selected.getType());
            intent.putExtra("genre", selected.getGenre());
            intent.putExtra("status", selected.getStatus());
            intent.putExtra("rating", selected.getRating());
            intent.putExtra("releaseDate", selected.getReleaseDate());
            intent.putExtra("reminderTime", selected.getReminderTime());
            intent.putExtra("favorite", selected.isFavorite());
            intent.putExtra("synopsis", selected.getSynopsis());
            detailsLauncher.launch(intent);
        });

        fabAdd.setOnClickListener(v -> openAddMedia());
    }

    private void seedMockData() {
        allMedia.add(new Media(1, "Inception", getString(R.string.type_movie), "Sci-Fi",
                getString(R.string.status_completed), 5.0f, "2010-07-16", "21:00",
                true, "Un voleur qui s'infiltre dans les rêves pour implanter une idée."));
        allMedia.add(new Media(2, "Breaking Bad", getString(R.string.type_series), "Drame",
                getString(R.string.status_watching), 4.5f, "2008-01-20", "22:30",
                true, "Un professeur de chimie devient fabricant de méthamphétamine."));
        allMedia.add(new Media(3, "The Witcher", getString(R.string.type_series), "Fantastique",
                getString(R.string.status_to_watch), 4.0f, "2019-12-20", "20:00",
                false, "Geralt de Riv, un chasseur de monstres solitaire sur un continent hostile."));
        allMedia.add(new Media(4, "Interstellar", getString(R.string.type_movie), "Sci-Fi",
                getString(R.string.status_completed), 5.0f, "2014-11-05", "21:15",
                true, "Une équipe d'explorateurs voyage à travers un trou de ver dans l'espace."));
    }

    private void setupSpinners() {
        String[] types = {"Tous", getString(R.string.type_movie), getString(R.string.type_series)};
        String[] statuses = {"Tous", getString(R.string.status_to_watch),
                getString(R.string.status_watching), getString(R.string.status_completed)};

        spFilterType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        spFilterStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                applyFilters();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };

        spFilterType.setOnItemSelectedListener(filterListener);
        spFilterStatus.setOnItemSelectedListener(filterListener);
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        String selectedType = (String) spFilterType.getSelectedItem();
        String selectedStatus = (String) spFilterStatus.getSelectedItem();

        displayedMedia.clear();
        for (Media m : allMedia) {
            boolean matchTitle = m.getTitle().toLowerCase().contains(query);
            boolean matchType = "Tous".equals(selectedType) || m.getType().equals(selectedType);
            boolean matchStatus = "Tous".equals(selectedStatus) || m.getStatus().equals(selectedStatus);
            if (matchTitle && matchType && matchStatus) {
                displayedMedia.add(m);
            }
        }
        adapter.notifyDataSetChanged();
        tvEmptyList.setVisibility(displayedMedia.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openAddMedia() {
        Intent intent = new Intent(MainActivity.this, AddEditMediaActivity.class);
        intent.putExtra("mode", "ADD");
        formLauncher.launch(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_add) {
            openAddMedia();
            return true;
        } else if (id == R.id.menu_stats) {
            int movies = 0, series = 0, toWatch = 0, watching = 0, completed = 0;
            float sumRating = 0f;
            for (Media m : allMedia) {
                if (getString(R.string.type_movie).equals(m.getType())) movies++;
                else series++;

                if (getString(R.string.status_to_watch).equals(m.getStatus())) toWatch++;
                else if (getString(R.string.status_watching).equals(m.getStatus())) watching++;
                else if (getString(R.string.status_completed).equals(m.getStatus())) completed++;

                sumRating += m.getRating();
            }
            float avgRating = allMedia.isEmpty() ? 0f : sumRating / allMedia.size();

            Intent intent = new Intent(MainActivity.this, StatsActivity.class);
            intent.putExtra("moviesCount", movies);
            intent.putExtra("seriesCount", series);
            intent.putExtra("toWatchCount", toWatch);
            intent.putExtra("watchingCount", watching);
            intent.putExtra("completedCount", completed);
            intent.putExtra("avgRating", avgRating);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_profile) {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            intent.putExtra("username", currentUsername);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_sort_title) {
            Collections.sort(allMedia, Comparator.comparing(Media::getTitle, String.CASE_INSENSITIVE_ORDER));
            applyFilters();
            return true;
        } else if (id == R.id.menu_sort_rating) {
            Collections.sort(allMedia, (a, b) -> Float.compare(b.getRating(), a.getRating()));
            applyFilters();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override protected void onStart() { super.onStart(); Log.d(TAG, "onStart"); }
    @Override protected void onResume() { super.onResume(); Log.d(TAG, "onResume"); }
    @Override protected void onPause() { super.onPause(); Log.d(TAG, "onPause"); }
    @Override protected void onStop() { super.onStop(); Log.d(TAG, "onStop"); }
    @Override protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy"); }
}