package com.example.watchlist;

import android.content.Intent;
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
- Fichier       : RegisterActivity.java
- Description   : Validation de l'inscription avec enregistrement SQLite et renvoi vers LoginActivity
- Responsable(s):
- - NOURI Imane
 */
public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.auth_bg_top));

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        EditText etUser = findViewById(R.id.etRegUsername);
        EditText etEmail = findViewById(R.id.etRegEmail);
        EditText etPass = findViewById(R.id.etRegPassword);
        EditText etConfirm = findViewById(R.id.etRegConfirm);
        CheckBox cbTerms = findViewById(R.id.cbTerms);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> {
            String user = etUser.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String confirm = etConfirm.getText().toString().trim();

            if (user.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty() || !cbTerms.isChecked()) {
                Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            if (pass.length() < 4) {
                Toast.makeText(this, getString(R.string.err_invalid_credentials), Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirm)) {
                Toast.makeText(this, getString(R.string.err_password_mismatch), Toast.LENGTH_SHORT).show();
                return;
            }

            if (!dbHelper.registerUser(user, email, pass)) {
                Toast.makeText(this, getString(R.string.err_username_exists), Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, getString(R.string.msg_register_success), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("username", user);
            startActivity(intent);
            finish();
        });

        tvGoLogin.setOnClickListener(v -> finish());
    }
}
