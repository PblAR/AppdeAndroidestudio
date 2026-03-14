package com.example.ecolim2.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.ecolim2.R;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.models.User;
import com.example.ecolim2.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputLayout   tilName, tilEmail, tilSpecialty;
    private TextInputEditText etName, etEmail, etSpecialty;
    private MaterialButton    btnSave, btnDeleteAccount;
    private DatabaseHelper    db;
    private SessionManager    session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tilName          = findViewById(R.id.tilName);
        tilEmail         = findViewById(R.id.tilEmail);
        tilSpecialty     = findViewById(R.id.tilSpecialty);
        etName           = findViewById(R.id.etName);
        etEmail          = findViewById(R.id.etEmail);
        etSpecialty      = findViewById(R.id.etSpecialty);
        btnSave          = findViewById(R.id.btnSave);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);

        // Cargar datos actuales
        etName.setText(session.getUserName());
        etEmail.setText(session.getUserEmail());
        etSpecialty.setText(session.getUserSpecialty());

        btnSave.setOnClickListener(v -> saveProfile());
        btnDeleteAccount.setOnClickListener(v -> confirmDelete());
    }

    private void saveProfile() {
        tilName.setError(null); tilEmail.setError(null); tilSpecialty.setError(null);

        String name  = get(etName);
        String email = get(etEmail);
        String spec  = get(etSpecialty);

        if (TextUtils.isEmpty(name))  { tilName.setError("Ingresa tu nombre");        return; }
        if (TextUtils.isEmpty(email)) { tilEmail.setError("Ingresa tu correo");        return; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Correo inválido"); return;
        }
        if (TextUtils.isEmpty(spec))  { tilSpecialty.setError("Ingresa especialidad"); return; }

        User user = new User(name, email, "", spec);
        user.setId(session.getUserId());

        new Thread(() -> {
            boolean ok = db.updateUser(user);
            runOnUiThread(() -> {
                if (ok) {
                    session.updateSession(name, email, spec);
                    Toast.makeText(this, "Perfil actualizado ✅", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error. ¿El correo ya existe?",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("⚠ Eliminar cuenta")
                .setMessage("Se eliminarán tu cuenta y TODOS tus datos. ¿Continuar?")
                .setPositiveButton("Eliminar", (d, w) -> deleteAccount())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deleteAccount() {
        int userId = session.getUserId();
        new Thread(() -> {
            boolean ok = db.deleteUser(userId);
            runOnUiThread(() -> {
                if (ok) {
                    session.logout();
                    Toast.makeText(this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finishAffinity();
                } else {
                    Toast.makeText(this, "Error al eliminar la cuenta",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private String get(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}