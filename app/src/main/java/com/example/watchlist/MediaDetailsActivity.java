package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/*
 * Projet        : Watchlist - Application mobile de gestion des films et séries
 * Fichier       : MediaDetailsActivity.java
 * Description   : Affichage des détails, affiche poster, bande-annonce, PopupMenu et suppression
 * Responsable(s):
 * - NOURI Imane
 * - TEGHLAOUI Sara
 */
public class MediaDetailsActivity extends AppCompatActivity {

    private int mediaId;
    private String title, type, genre, status, releaseDate, reminderTime, synopsis, posterUrl, videoUrl;
    private float rating;
    private boolean favorite;
    private boolean modified = false;

    private ImageView ivPoster;
    private TextView tvTitle, tvMeta, tvSynopsis;
    private RatingBar rbRating;
    private Spinner spStatus;
    private CheckBox cbFav;
    private Button btnWatchTrailer;
    private String[] statuses;

    private final ActivityResultLauncher<Intent> editLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    title = data.getStringExtra("title");
                    type = data.getStringExtra("type");
                    genre = data.getStringExtra("genre");
                    status = data.getStringExtra("status");
                    rating = data.getFloatExtra("rating", rating);
                    releaseDate = data.getStringExtra("releaseDate");
                    reminderTime = data.getStringExtra("reminderTime");
                    favorite = data.getBooleanExtra("favorite", favorite);
                    synopsis = data.getStringExtra("synopsis");
                    String pUrl = data.getStringExtra("posterUrl");
                    if (pUrl != null) posterUrl = pUrl;
                    String vUrl = data.getStringExtra("videoUrl");
                    if (vUrl != null) videoUrl = vUrl;
                    modified = true;
                    bindViews();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media_details);

        Toolbar toolbar = findViewById(R.id.toolbarDetails);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Intent in = getIntent();
        mediaId = in.getIntExtra("id", -1);
        title = in.getStringExtra("title");
        type = in.getStringExtra("type");
        genre = in.getStringExtra("genre");
        status = in.getStringExtra("status");
        rating = in.getFloatExtra("rating", 0f);
        releaseDate = in.getStringExtra("releaseDate");
        reminderTime = in.getStringExtra("reminderTime");
        favorite = in.getBooleanExtra("favorite", false);
        synopsis = in.getStringExtra("synopsis");
        posterUrl = in.getStringExtra("posterUrl");
        videoUrl = in.getStringExtra("videoUrl");
        if (posterUrl == null) posterUrl = "";
        if (videoUrl == null) videoUrl = "";

        ivPoster = findViewById(R.id.ivDetailPoster);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvMeta = findViewById(R.id.tvDetailMeta);
        rbRating = findViewById(R.id.rbDetailRating);
        spStatus = findViewById(R.id.spDetailStatus);
        cbFav = findViewById(R.id.cbDetailFavorite);
        tvSynopsis = findViewById(R.id.tvDetailSynopsis);
        btnWatchTrailer = findViewById(R.id.btnWatchTrailer);
        Button btnOptions = findViewById(R.id.btnDetailOptions);

        statuses = new String[]{
                getString(R.string.status_to_watch),
                getString(R.string.status_watching),
                getString(R.string.status_completed)
        };
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));

        bindViews();

        toolbar.setNavigationOnClickListener(v -> sendResultAndFinish());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                sendResultAndFinish();
            }
        });

        btnWatchTrailer.setOnClickListener(v -> {
            Intent player = new Intent(MediaDetailsActivity.this, VideoPlayerActivity.class);
            player.putExtra("title", title);
            player.putExtra("videoUrl", videoUrl);
            startActivity(player);
        });

        btnOptions.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, btnOptions);
            popup.getMenu().add(0, 1, 0, getString(R.string.action_edit));
            popup.getMenu().add(0, 2, 1, getString(R.string.action_delete));
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 1) {
                    Intent editIntent = new Intent(MediaDetailsActivity.this, AddEditMediaActivity.class);
                    editIntent.putExtra("mode", "EDIT");
                    editIntent.putExtra("id", mediaId);
                    editIntent.putExtra("title", title);
                    editIntent.putExtra("type", type);
                    editIntent.putExtra("genre", genre);
                    editIntent.putExtra("status", (String) spStatus.getSelectedItem());
                    editIntent.putExtra("rating", rating);
                    editIntent.putExtra("releaseDate", releaseDate);
                    editIntent.putExtra("reminderTime", reminderTime);
                    editIntent.putExtra("favorite", cbFav.isChecked());
                    editIntent.putExtra("synopsis", synopsis);
                    editIntent.putExtra("posterUrl", posterUrl);
                    editIntent.putExtra("videoUrl", videoUrl);
                    editLauncher.launch(editIntent);
                    return true;
                } else if (item.getItemId() == 2) {
                    new AlertDialog.Builder(this)
                            .setTitle(getString(R.string.action_delete))
                            .setMessage("Confirmer la suppression de « " + title + " » ?")
                            .setPositiveButton("Oui", (dialog, which) -> {
                                Intent res = new Intent();
                                res.putExtra("id", mediaId);
                                res.putExtra("deleted", true);
                                setResult(RESULT_OK, res);
                                Toast.makeText(this, getString(R.string.msg_deleted), Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .setNegativeButton("Non", null)
                            .show();
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private void bindViews() {
        ImageLoader.loadInto(ivPoster, posterUrl, R.drawable.ic_default_poster);
        tvTitle.setText(title);
        tvMeta.setText(type + " • " + genre + " • Sortie : " + releaseDate + " • Rappel : " + reminderTime);
        rbRating.setRating(rating);
        cbFav.setChecked(favorite);
        tvSynopsis.setText(synopsis);

        btnWatchTrailer.setVisibility(videoUrl != null && !videoUrl.trim().isEmpty() ? View.VISIBLE : View.GONE);

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(status)) {
                spStatus.setSelection(i);
                break;
            }
        }
    }

    private void sendResultAndFinish() {
        Intent res = new Intent();
        res.putExtra("id", mediaId);
        res.putExtra("deleted", false);
        res.putExtra("modified", modified);
        res.putExtra("title", title);
        res.putExtra("type", type);
        res.putExtra("genre", genre);
        res.putExtra("status", (String) spStatus.getSelectedItem());
        res.putExtra("rating", rating);
        res.putExtra("releaseDate", releaseDate);
        res.putExtra("reminderTime", reminderTime);
        res.putExtra("favorite", cbFav.isChecked());
        res.putExtra("synopsis", synopsis);
        res.putExtra("posterUrl", posterUrl);
        res.putExtra("videoUrl", videoUrl);
        setResult(RESULT_OK, res);
        finish();
    }
}
