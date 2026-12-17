package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.ArrayList;
import java.util.List;

/**
 * Activity allowing users to browse popular movies/series or search online via REST APIs
 * and save selected items directly into the local SQLite database.
 */
public class DiscoverApiActivity extends AppCompatActivity {

    private final List<Media> apiResults = new ArrayList<>();
    private DiscoverApiAdapter adapter;
    private DatabaseHelper dbHelper;
    private MovieApiService apiService;

    private EditText etSearch;
    private Spinner spFilterType;
    private ProgressBar pbLoading;
    private TextView tvStatus;
    private boolean addedAny = false;
    private boolean initialSpinnerCallback = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_discover_api);

        Toolbar toolbar = findViewById(R.id.toolbarDiscover);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finishWithResult());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishWithResult();
            }
        });

        dbHelper = new DatabaseHelper(this);
        apiService = new MovieApiService(this);

        etSearch = findViewById(R.id.etApiSearch);
        Button btnSearch = findViewById(R.id.btnApiSearch);
        spFilterType = findViewById(R.id.spApiFilterType);
        ListView lvApiMedia = findViewById(R.id.lvApiMedia);
        pbLoading = findViewById(R.id.pbApiLoading);
        tvStatus = findViewById(R.id.tvApiStatus);

        String[] filters = {
                getString(R.string.filter_all),
                getString(R.string.type_movie),
                getString(R.string.type_series)
        };
        spFilterType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filters));

        adapter = new DiscoverApiAdapter(this, apiResults, dbHelper, this::saveMediaToWatchlist);
        lvApiMedia.setAdapter(adapter);

        lvApiMedia.setOnItemClickListener((parent, view, position, id) -> {
            Media selected = apiResults.get(position);
            showApiItemPreview(selected);
        });

        btnSearch.setOnClickListener(v -> performSearch());
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });

        spFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (initialSpinnerCallback) {
                    initialSpinnerCallback = false;
                    return;
                }
                performSearch();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        performSearch();
    }

    private String getSelectedApiFilter() {
        int pos = spFilterType.getSelectedItemPosition();
        if (pos == 1) return MovieApiService.FILTER_MOVIE;
        if (pos == 2) return MovieApiService.FILTER_SERIES;
        return MovieApiService.FILTER_ALL;
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim();
        String filter = getSelectedApiFilter();

        pbLoading.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
        apiResults.clear();
        adapter.notifyDataSetChanged();

        apiService.searchMedia(query, filter, new MovieApiService.ApiListCallback() {
            @Override
            public void onSuccess(List<Media> results) {
                pbLoading.setVisibility(View.GONE);
                apiResults.clear();
                apiResults.addAll(results);
                adapter.notifyDataSetChanged();
                if (results.isEmpty()) {
                    tvStatus.setText(R.string.msg_api_no_results);
                    tvStatus.setVisibility(View.VISIBLE);
                } else {
                    tvStatus.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String message) {
                pbLoading.setVisibility(View.GONE);
                tvStatus.setText(getString(R.string.msg_api_error, message));
                tvStatus.setVisibility(View.VISIBLE);
            }
        });
    }

    private void saveMediaToWatchlist(Media media) {
        if (dbHelper.existsMediaByTitleAndType(media.getTitle(), media.getType())) {
            Toast.makeText(this, R.string.msg_already_in_watchlist, Toast.LENGTH_SHORT).show();
            return;
        }
        Media copy = new Media(
                0,
                media.getTitle(),
                media.getType(),
                media.getGenre(),
                media.getStatus(),
                media.getRating(),
                media.getReleaseDate(),
                media.getReminderTime(),
                media.isFavorite(),
                media.getSynopsis(),
                media.getPosterUrl(),
                media.getVideoUrl()
        );
        dbHelper.insertMedia(copy);
        addedAny = true;
        adapter.notifyDataSetChanged();
        Toast.makeText(this, R.string.msg_added_from_api, Toast.LENGTH_SHORT).show();
    }

    private void showApiItemPreview(Media media) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(media.getTitle())
                .setMessage(media.getType() + " • " + media.getGenre() + " • " + media.getReleaseDate()
                        + "\n\n" + media.getSynopsis())
                .setNegativeButton(R.string.btn_cancel, null);

        if (!dbHelper.existsMediaByTitleAndType(media.getTitle(), media.getType())) {
            builder.setPositiveButton(R.string.btn_add_watchlist, (d, w) -> saveMediaToWatchlist(media));
        }

        if (media.getVideoUrl() != null && !media.getVideoUrl().isEmpty()) {
            builder.setNeutralButton(R.string.btn_watch_trailer, (d, w) -> {
                Intent i = new Intent(DiscoverApiActivity.this, VideoPlayerActivity.class);
                i.putExtra("title", media.getTitle());
                i.putExtra("videoUrl", media.getVideoUrl());
                startActivity(i);
            });
        }

        builder.show();
    }

    private void finishWithResult() {
        if (addedAny) {
            setResult(RESULT_OK);
        }
        finish();
    }
}
