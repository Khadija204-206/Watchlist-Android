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
import android.widget.Button;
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
 * Description   : Liste principale persistée en SQLite, filtrage, recherche et accès API
 * Responsable(s):
 * - NASSIF Asmaa
 * - NOURI Imane
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lifecycle_Main";
    private final List<Media> allMedia = new ArrayList<>();
    private final List<Media> displayedMedia = new ArrayList<>();
    private MediaAdapter adapter;
    private DatabaseHelper dbHelper;
    private EditText etSearch;
    private Spinner spFilterType, spFilterStatus;
    private TextView tvEmptyList;
    private String currentUsername = "Utilisateur";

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
                    String posterUrl = data.getStringExtra("posterUrl");
                    String videoUrl = data.getStringExtra("videoUrl");

                    if ("EDIT".equals(mode)) {
                        Media updated = new Media(id, title, type, genre, status,
                                rating, date, reminder, fav, synopsis, posterUrl, videoUrl);
                        dbHelper.updateMedia(updated);
                    } else {
                        Media created = new Media(0, title, type, genre, status,
                                rating, date, reminder, fav, synopsis, posterUrl, videoUrl);
                        dbHelper.insertMedia(created);
                    }
                    loadMediaFromDatabase();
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
                        dbHelper.deleteMedia(id);
                    } else {
                        Media existing = dbHelper.getMediaById(id);
                        if (existing != null) {
                            if (data.getBooleanExtra("modified", false)) {
                                String t = data.getStringExtra("title");
                                String ty = data.getStringExtra("type");
                                String g = data.getStringExtra("genre");
                                float r = data.getFloatExtra("rating", existing.getRating());
                                String d = data.getStringExtra("releaseDate");
                                String rem = data.getStringExtra("reminderTime");
                                String syn = data.getStringExtra("synopsis");
                                String pUrl = data.getStringExtra("posterUrl");
                                String vUrl = data.getStringExtra("videoUrl");

                                if (t != null) existing.setTitle(t);
                                if (ty != null) existing.setType(ty);
                                if (g != null) existing.setGenre(g);
                                existing.setRating(r);
                                if (d != null) existing.setReleaseDate(d);
                                if (rem != null) existing.setReminderTime(rem);
                                if (syn != null) existing.setSynopsis(syn);
                                if (pUrl != null) existing.setPosterUrl(pUrl);
                                if (vUrl != null) existing.setVideoUrl(vUrl);
                            }
                            String newStatus = data.getStringExtra("status");
                            if (newStatus != null) existing.setStatus(newStatus);
                            existing.setFavorite(data.getBooleanExtra("favorite", existing.isFavorite()));
                            dbHelper.updateMedia(existing);
                        }
                    }
                    loadMediaFromDatabase();
                    applyFilters();
                }
            }
    );

    private final ActivityResultLauncher<Intent> discoverLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                loadMediaFromDatabase();
                applyFilters();
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);

        dbHelper = new DatabaseHelper(this);

        String userExtra = getIntent().getStringExtra("username");
        if (userExtra != null && !userExtra.isEmpty()) {
            currentUsername = userExtra;
        }

        etSearch = findViewById(R.id.etSearch);
        spFilterType = findViewById(R.id.spFilterType);
        spFilterStatus = findViewById(R.id.spFilterStatus);
        Button btnDiscoverApi = findViewById(R.id.btnDiscoverApi);
        ListView lvMedia = findViewById(R.id.lvMedia);
        tvEmptyList = findViewById(R.id.tvEmptyList);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddMedia);

        loadMediaFromDatabase();
        displayedMedia.addAll(allMedia);
        adapter = new MediaAdapter(this, displayedMedia);
        lvMedia.setAdapter(adapter);

        fetchMissingTrailers();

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
            intent.putExtra("posterUrl", selected.getPosterUrl());
            intent.putExtra("videoUrl", selected.getVideoUrl());
            detailsLauncher.launch(intent);
        });

        btnDiscoverApi.setOnClickListener(v -> openDiscoverApi());
        fabAdd.setOnClickListener(v -> openAddMedia());
    }

    /**
     * Pour chaque film sans vidéo, cherche la vraie bande-annonce (iTunes) et la sauvegarde.
     * Les séries n'ont pas de source de bande-annonce : elles restent sans vidéo.
     */
    private void fetchMissingTrailers() {
        MovieApiService trailerService = new MovieApiService(this);
        String movieLabel = getString(R.string.type_movie);
        for (Media m : new ArrayList<>(allMedia)) {
            boolean noVideo = m.getVideoUrl() == null || m.getVideoUrl().trim().isEmpty();
            if (!noVideo || !movieLabel.equals(m.getType())) continue;

            trailerService.searchMedia(m.getTitle(), MovieApiService.FILTER_MOVIE,
                    new MovieApiService.ApiListCallback() {
                        @Override
                        public void onSuccess(List<Media> results) {
                            for (Media r : results) {
                                boolean sameTitle = r.getTitle() != null
                                        && r.getTitle().equalsIgnoreCase(m.getTitle());
                                boolean hasVideo = r.getVideoUrl() != null
                                        && !r.getVideoUrl().isEmpty();
                                if (sameTitle && hasVideo) {
                                    String poster = (m.getPosterUrl() == null || m.getPosterUrl().isEmpty())
                                            ? r.getPosterUrl() : m.getPosterUrl();
                                    dbHelper.updateMediaLinks(m.getId(), poster, r.getVideoUrl());
                                    m.setVideoUrl(r.getVideoUrl());
                                    m.setPosterUrl(poster);
                                    return;
                                }
                            }
                        }

                        @Override
                        public void onError(String message) {
                            Log.w(TAG, "Trailer lookup failed: " + message);
                        }
                    });
        }
    }

    private void loadMediaFromDatabase() {
        allMedia.clear();
        allMedia.addAll(dbHelper.getAllMedia());
    }

    private void setupSpinners() {
        String[] types = {getString(R.string.filter_all), getString(R.string.type_movie), getString(R.string.type_series)};
        String[] statuses = {getString(R.string.filter_all), getString(R.string.status_to_watch),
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
        String allLabel = getString(R.string.filter_all);

        displayedMedia.clear();
        for (Media m : allMedia) {
            boolean matchTitle = m.getTitle().toLowerCase().contains(query);
            boolean matchType = allLabel.equals(selectedType) || m.getType().equals(selectedType);
            boolean matchStatus = allLabel.equals(selectedStatus) || m.getStatus().equals(selectedStatus);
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

    private void openDiscoverApi() {
        Intent intent = new Intent(MainActivity.this, DiscoverApiActivity.class);
        discoverLauncher.launch(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_discover_api) {
            openDiscoverApi();
            return true;
        } else if (id == R.id.menu_add) {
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
