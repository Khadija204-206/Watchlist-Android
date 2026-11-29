package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.Locale;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : StatsActivity.java
- Description   : Affichage des statistiques reçues via Intent
- Responsable(s):
-- TEGHLAOUI Sara
 */
public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        Toolbar toolbar = findViewById(R.id.toolbarStats);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        Intent in = getIntent();
        int movies = in.getIntExtra("moviesCount", 0);
        int series = in.getIntExtra("seriesCount", 0);
        int toWatch = in.getIntExtra("toWatchCount", 0);
        int watching = in.getIntExtra("watchingCount", 0);
        int completed = in.getIntExtra("completedCount", 0);
        float avgRating = in.getFloatExtra("avgRating", 0f);

        ((TextView) findViewById(R.id.tvStatMovies)).setText(String.valueOf(movies));
        ((TextView) findViewById(R.id.tvStatSeries)).setText(String.valueOf(series));
        ((TextView) findViewById(R.id.tvStatToWatch)).setText(String.valueOf(toWatch));
        ((TextView) findViewById(R.id.tvStatWatching)).setText(String.valueOf(watching));
        ((TextView) findViewById(R.id.tvStatCompleted)).setText(String.valueOf(completed));
        ((TextView) findViewById(R.id.tvStatAvgRating)).setText(
                String.format(Locale.getDefault(), "%.1f / 5", avgRating));
    }
}