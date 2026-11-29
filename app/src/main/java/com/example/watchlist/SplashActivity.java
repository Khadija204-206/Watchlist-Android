package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : SplashActivity.java
- Description   : Écran d'accueil temporaire redirigeant vers LoginActivity
- Responsable(s):
- - NASSIF Asmaa
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }, 2000);
    }
}