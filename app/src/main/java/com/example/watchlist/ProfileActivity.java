package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : ProfileActivity.java
- Description   : Gestion du profil, du switch de thème et de la déconnexion
- Responsable(s):
- - NASSIF Asmaa
- - TEGHLAOUI Sara
 */
public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        String username = getIntent().getStringExtra("username");
        if (username == null || username.isEmpty()) {
            username = "Utilisateur";
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        TextView tvUsername = findViewById(R.id.tvProfileUsername);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);
        Switch swDark = findViewById(R.id.swDarkTheme);
        Button btnLogout = findViewById(R.id.btnLogout);

        tvUsername.setText(username);
        tvEmail.setText(dbHelper.getUserEmail(username));

        swDark.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);
        swDark.setOnCheckedChangeListener((buttonView, isChecked) ->
                AppCompatDelegate.setDefaultNightMode(isChecked
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO));

        btnLogout.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(getString(R.string.btn_logout))
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    Toast.makeText(this, getString(R.string.msg_logout_success), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Non", null)
                .show());
    }
}