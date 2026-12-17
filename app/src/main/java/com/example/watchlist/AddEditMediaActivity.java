package com.example.watchlist;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.Calendar;
import java.util.Locale;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : AddEditMediaActivity.java
- Description   : Formulaire d'ajout ou d'édition avec auto-remplissage API, DatePickerDialog et TimePickerDialog
- Responsable(s):
- - NASSIF Asmaa
- - TEGHLAOUI Sara
 */
public class AddEditMediaActivity extends AppCompatActivity {

    private String mode = "ADD";
    private int mediaId = -1;
    private String posterUrl = "";
    private String videoUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_media);

        Toolbar toolbar = findViewById(R.id.toolbarForm);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        EditText etTitle = findViewById(R.id.etFormTitle);
        Button btnAutofillApi = findViewById(R.id.btnAutofillApi);
        RadioGroup rgType = findViewById(R.id.rgType);
        RadioButton rbMovie = findViewById(R.id.rbMovie);
        RadioButton rbSeries = findViewById(R.id.rbSeries);
        Spinner spGenre = findViewById(R.id.spGenre);
        Spinner spStatus = findViewById(R.id.spStatus);
        RatingBar rbRating = findViewById(R.id.rbFormRating);
        Button btnPickDate = findViewById(R.id.btnPickDate);
        TextView tvDate = findViewById(R.id.tvSelectedDate);
        Button btnPickTime = findViewById(R.id.btnPickTime);
        TextView tvTime = findViewById(R.id.tvSelectedTime);
        CheckBox cbFav = findViewById(R.id.cbFavorite);
        EditText etSynopsis = findViewById(R.id.etSynopsis);
        EditText etVideoUrl = findViewById(R.id.etVideoUrl);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        String[] genres = {"Action", "Drame", "Sci-Fi", "Comédie", "Fantastique", "Thriller"};
        String[] statuses = {getString(R.string.status_to_watch),
                getString(R.string.status_watching), getString(R.string.status_completed)};

        spGenre.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, genres));
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));

        MovieApiService apiService = new MovieApiService(this);

        Intent incoming = getIntent();
        if (incoming.getStringExtra("mode") != null) {
            mode = incoming.getStringExtra("mode");
        }

        if ("EDIT".equals(mode)) {
            setTitle(getString(R.string.title_edit_media));
            mediaId = incoming.getIntExtra("id", -1);
            etTitle.setText(incoming.getStringExtra("title"));

            String type = incoming.getStringExtra("type");
            if (getString(R.string.type_series).equals(type)) {
                rbSeries.setChecked(true);
            } else {
                rbMovie.setChecked(true);
            }

            setSpinnerValue(spGenre, genres, incoming.getStringExtra("genre"));
            setSpinnerValue(spStatus, statuses, incoming.getStringExtra("status"));
            rbRating.setRating(incoming.getFloatExtra("rating", 4.0f));

            String d = incoming.getStringExtra("releaseDate");
            if (d != null && !d.isEmpty()) tvDate.setText(d);

            String t = incoming.getStringExtra("reminderTime");
            if (t != null && !t.isEmpty()) tvTime.setText(t);

            cbFav.setChecked(incoming.getBooleanExtra("favorite", false));
            etSynopsis.setText(incoming.getStringExtra("synopsis"));

            String pUrl = incoming.getStringExtra("posterUrl");
            if (pUrl != null) posterUrl = pUrl;
            String vUrl = incoming.getStringExtra("videoUrl");
            if (vUrl != null) {
                videoUrl = vUrl;
                etVideoUrl.setText(vUrl);
            }
        } else {
            setTitle(getString(R.string.title_add_media));
        }

        btnAutofillApi.setOnClickListener(v -> {
            String query = etTitle.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, R.string.err_title_required, Toast.LENGTH_SHORT).show();
                return;
            }
            boolean isSeries = rgType.getCheckedRadioButtonId() == R.id.rbSeries;
            btnAutofillApi.setEnabled(false);
            apiService.lookupBestMatch(query, isSeries, new MovieApiService.SingleMatchCallback() {
                @Override
                public void onFound(Media match) {
                    btnAutofillApi.setEnabled(true);
                    etTitle.setText(match.getTitle());
                    setSpinnerValue(spGenre, genres, match.getGenre());
                    rbRating.setRating(match.getRating());
                    if (match.getReleaseDate() != null && !match.getReleaseDate().isEmpty()) {
                        tvDate.setText(match.getReleaseDate());
                    }
                    if (match.getSynopsis() != null && !match.getSynopsis().isEmpty()) {
                        etSynopsis.setText(match.getSynopsis());
                    }
                    posterUrl = match.getPosterUrl();
                    videoUrl = match.getVideoUrl();
                    // On ne remplace pas un lien saisi manuellement (ex: film complet)
                    if (etVideoUrl.getText().toString().trim().isEmpty()) {
                        etVideoUrl.setText(videoUrl);
                    }
                    Toast.makeText(AddEditMediaActivity.this, R.string.msg_api_autofilled, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onNotFound() {
                    btnAutofillApi.setEnabled(true);
                    Toast.makeText(AddEditMediaActivity.this, R.string.msg_api_no_results, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    btnAutofillApi.setEnabled(true);
                    Toast.makeText(AddEditMediaActivity.this,
                            getString(R.string.msg_api_error, message), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                    tvDate.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnPickTime.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) ->
                    tvTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)),
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                new AlertDialog.Builder(this)
                        .setTitle(getString(R.string.app_name))
                        .setMessage(getString(R.string.err_title_required))
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            String typedVideoUrl = etVideoUrl.getText().toString().trim();
            if (!typedVideoUrl.isEmpty()
                    && !typedVideoUrl.startsWith("http://")
                    && !typedVideoUrl.startsWith("https://")) {
                etVideoUrl.setError(getString(R.string.err_invalid_video_url));
                etVideoUrl.requestFocus();
                return;
            }
            videoUrl = typedVideoUrl;

            String selectedType = rgType.getCheckedRadioButtonId() == R.id.rbSeries
                    ? getString(R.string.type_series) : getString(R.string.type_movie);

            Intent result = new Intent();
            result.putExtra("mode", mode);
            result.putExtra("id", mediaId);
            result.putExtra("title", title);
            result.putExtra("type", selectedType);
            result.putExtra("genre", (String) spGenre.getSelectedItem());
            result.putExtra("status", (String) spStatus.getSelectedItem());
            result.putExtra("rating", rbRating.getRating());
            result.putExtra("releaseDate", tvDate.getText().toString());
            result.putExtra("reminderTime", tvTime.getText().toString());
            result.putExtra("favorite", cbFav.isChecked());
            result.putExtra("synopsis", etSynopsis.getText().toString().trim());
            result.putExtra("posterUrl", posterUrl);
            result.putExtra("videoUrl", videoUrl);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    private void setSpinnerValue(Spinner spinner, String[] values, String target) {
        if (target == null) return;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(target)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}
