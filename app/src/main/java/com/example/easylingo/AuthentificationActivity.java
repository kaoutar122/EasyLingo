package com.example.easylingo;

// Projet EasyLingo — Écran de connexion simulée. Responsable : Kaoutar El-Houssaini.

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AuthentificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_authentification);

        TextInputLayout emailLayout = findViewById(R.id.email_layout);
        TextInputLayout passwordLayout = findViewById(R.id.password_layout);
        TextInputEditText emailField = findViewById(R.id.email_field);
        TextInputEditText passwordField = findViewById(R.id.password_field);

        findViewById(R.id.sign_in).setOnClickListener(view -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString();

            boolean validEmail = Patterns.EMAIL_ADDRESS.matcher(email).matches();
            boolean validPassword = !password.trim().isEmpty();
            emailLayout.setError(validEmail ? null : getString(R.string.auth_email_error));
            passwordLayout.setError(validPassword ? null : getString(R.string.auth_password_error));

            if (!validEmail) {
                emailField.requestFocus();
                return;
            }
            if (!validPassword) {
                passwordField.requestFocus();
                return;
            }

            Intent intent = new Intent(this, ChoixLangueActivity.class);
            intent.putExtra(ChoixLangueActivity.EXTRA_EMAIL, email);
            startActivity(intent);
            finish();
        });
    }
}
