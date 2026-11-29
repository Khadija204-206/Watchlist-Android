package com.example.watchlist;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : LoginActivity.java
- Description   : Gestion de l'authentification et navigation vers MainActivity ou RegisterActivity
- Responsable(s):
- - NASSIF Asmaa
- - BARAOUZE Khadija
 */
public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etUsername = findViewById(R.id.etLoginUsername);
        EditText etPassword = findViewById(R.id.etLoginPassword);
        CheckBox cbRemember = findViewById(R.id.cbRememberMe);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        String prefilledUser = getIntent().getStringExtra("username");
        if (prefilledUser != null && !prefilledUser.isEmpty()) {
            etUsername.setText(prefilledUser);
        }

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            if (pass.length() < 4) {
                Toast.makeText(this, getString(R.string.err_invalid_credentials), Toast.LENGTH_SHORT).show();
                return;
            }

            if (cbRemember.isChecked()) {
                Toast.makeText(this, getString(R.string.remember_me) + " : " + user, Toast.LENGTH_SHORT).show();
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("username", user);
            startActivity(intent);
        });

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }
}