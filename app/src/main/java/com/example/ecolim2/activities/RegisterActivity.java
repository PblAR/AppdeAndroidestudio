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

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout   tilName, tilEmail, tilSpecialty, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etSpecialty, etPassword, etConfirm;
    private MaterialButton    btnRegister, btnGoLogin;
    private ProgressBar       progressBar;
    private DatabaseHelper    db;
    private SessionManager    session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        tilName      = findViewById(R.id.tilName);
        tilEmail     = findViewById(R.id.tilEmail);
        tilSpecialty = findViewById(R.id.tilSpecialty);
        tilPassword  = findViewById(R.id.tilPassword);
        tilConfirm   = findViewById(R.id.tilConfirmPassword);
        etName       = findViewById(R.id.etName);
        etEmail      = findViewById(R.id.etEmail);
        etSpecialty  = findViewById(R.id.etSpecialty);
        etPassword   = findViewById(R.id.etPassword);
        etConfirm    = findViewById(R.id.etConfirmPassword);
        btnRegister  = findViewById(R.id.btnRegister);
        btnGoLogin   = findViewById(R.id.btnGoLogin);
        progressBar  = findViewById(R.id.progressBar);

        btnRegister.setOnClickListener(v -> attemptRegister());
        btnGoLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        clearErrors();

        String name  = get(etName);
        String email = get(etEmail);
        String spec  = get(etSpecialty);
        String pass  = get(etPassword);
        String conf  = get(etConfirm);

        if (TextUtils.isEmpty(name))  { tilName.setError("Ingresa tu nombre");        return; }
        if (TextUtils.isEmpty(email)) { tilEmail.setError("Ingresa tu correo");        return; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo inválido"); return;
        }
        if (TextUtils.isEmpty(spec))  { tilSpecialty.setError("Ingresa especialidad"); return; }
        if (pass.length() < 6)        { tilPassword.setError("Mínimo 6 caracteres");   return; }
        if (!pass.equals(conf))       { tilConfirm.setError("Las contraseñas no coinciden"); return; }

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        new Thread(() -> {
            boolean taken = db.emailExists(email);
            runOnUiThread(() -> {
                if (taken) {
                    progressBar.setVisibility(View.GONE);
                    btnRegister.setEnabled(true);
                    tilEmail.setError("Este correo ya está registrado");
                    return;
                }
                boolean ok = db.registerUser(new User(name, email, pass, spec));
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                if (ok) {
                    User logged = db.loginUser(email, pass);
                    if (logged != null) {
                        session.createSession(logged.getId(), logged.getName(),
                                logged.getEmail(), logged.getSpecialty());
                        startActivity(new Intent(this, DashboardActivity.class));
                        finishAffinity();
                    }
                } else {
                    Toast.makeText(this, "Error al registrar. Intenta de nuevo.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private String get(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void clearErrors() {
        tilName.setError(null); tilEmail.setError(null);
        tilSpecialty.setError(null); tilPassword.setError(null); tilConfirm.setError(null);
    }
}