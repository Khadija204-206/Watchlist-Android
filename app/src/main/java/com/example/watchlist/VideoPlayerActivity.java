package com.example.watchlist;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Simple in-app trailer/video player for Watchlist movies and series.
 */
public class VideoPlayerActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        Toolbar toolbar = findViewById(R.id.toolbarVideo);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        String title = getIntent().getStringExtra("title");
        String videoUrl = getIntent().getStringExtra("videoUrl");
        if (title != null && !title.isEmpty()) {
            setTitle(title);
        }

        VideoView videoView = findViewById(R.id.videoViewTrailer);
        ProgressBar pbLoading = findViewById(R.id.pbVideoLoading);

        if (videoUrl == null || videoUrl.trim().isEmpty()) {
            Toast.makeText(this, "Aucune vidéo disponible", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        MediaController controller = new MediaController(this);
        controller.setAnchorView(videoView);
        videoView.setMediaController(controller);
        videoView.setVideoURI(Uri.parse(videoUrl));

        videoView.setOnPreparedListener(mp -> {
            pbLoading.setVisibility(View.GONE);
            videoView.start();
        });

        videoView.setOnErrorListener((mp, what, extra) -> {
            pbLoading.setVisibility(View.GONE);
            Toast.makeText(this, getString(R.string.err_video_playback), Toast.LENGTH_SHORT).show();
            return true;
        });
    }
}
