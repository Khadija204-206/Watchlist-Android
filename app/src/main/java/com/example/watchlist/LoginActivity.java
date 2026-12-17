package com.example.watchlist;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : LoginActivity.java
- Description   : Gestion de l'authentification via SQLite et navigation vers MainActivity ou RegisterActivity
- Responsable(s):
- - NASSIF Asmaa
- - BARAOUZE Khadija
 */
public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "watchlist_prefs";
    public static final String KEY_REMEMBER_USER = "remembered_username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.auth_bg_top));

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        EditText etUsername = findViewById(R.id.etLoginUsername);
        EditText etPassword = findViewById(R.id.etLoginPassword);
        CheckBox cbRemember = findViewById(R.id.cbRememberMe);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);
        TextView tvDemoAccount = findViewById(R.id.tvDemoAccount);

        tvDemoAccount.setOnClickListener(v -> {
            etUsername.setText("admin");
            etPassword.setText("1234");
            Toast.makeText(this, getString(R.string.msg_demo_filled), Toast.LENGTH_SHORT).show();
        });

        String prefilledUser = getIntent().getStringExtra("username");
        if (prefilledUser != null && !prefilledUser.isEmpty()) {
            etUsername.setText(prefilledUser);
        } else {
            String remembered = prefs.getString(KEY_REMEMBER_USER, "");
            if (!remembered.isEmpty()) {
                etUsername.setText(remembered);
                cbRemember.setChecked(true);
            }
        }

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            if (!dbHelper.authenticateUser(user, pass)) {
                Toast.makeText(this, getString(R.string.err_invalid_credentials), Toast.LENGTH_SHORT).show();
                return;
            }

            if (cbRemember.isChecked()) {
                prefs.edit().putString(KEY_REMEMBER_USER, user).apply();
            } else {
                prefs.edit().remove(KEY_REMEMBER_USER).apply();
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("username", user);
            startActivity(intent);
            finish();
        });

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }
}
