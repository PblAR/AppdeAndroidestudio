package com.example.ecolim2.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecolim2.R;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.models.User;
import com.example.ecolim2.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout    tilEmail, tilPassword;
    private TextInputEditText  etEmail, etPassword;
    private MaterialButton     btnLogin, btnGoRegister;
    private ProgressBar        progressBar;
    private DatabaseHelper     db;
    private SessionManager     session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        tilEmail      = findViewById(R.id.tilEmail);
        tilPassword   = findViewById(R.id.tilPassword);
        etEmail       = findViewById(R.id.etEmail);
        etPassword    = findViewById(R.id.etPassword);
        btnLogin      = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        progressBar   = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String pass  = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Ingresa tu correo"); return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo inválido"); return;
        }
        if (TextUtils.isEmpty(pass)) {
            tilPassword.setError("Ingresa tu contraseña"); return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        new Thread(() -> {
            User user = db.loginUser(email, pass);
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                if (user != null) {
                    session.createSession(user.getId(), user.getName(),
                            user.getEmail(), user.getSpecialty());
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                } else {
                    tilPassword.setError("Correo o contraseña incorrectos");
                    Toast.makeText(this, "Credenciales incorrectas",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}